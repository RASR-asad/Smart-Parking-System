package com.controller;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.entity.CheweiyuyueEntity;
import com.entity.TingchechangEntity;
import com.entity.view.CheweiyuyueView;
import com.service.CheweiyuyueService;
import com.service.TingchechangService;
import com.utils.MPUtil;
import com.utils.PageUtils;
import com.utils.R;

/**
 * 车位预约
 * 后端接口
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
@RestController
@RequestMapping("/cheweiyuyue")
public class CheweiyuyueController {
    @Autowired
    private CheweiyuyueService cheweiyuyueService;
    
    @Autowired
    private TingchechangService tingchechangService;


    


    /**
     * 后端列表
     * @param myOnly 是否只查询自己的预约记录（true=我的预约，false/不传=管理预约）
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,CheweiyuyueEntity cheweiyuyue,
                @RequestParam(required = false) Double yuyueshizhangstart,
                @RequestParam(required = false) Double yuyueshizhangend,
                @RequestParam(required = false, defaultValue = "false") Boolean myOnly,
		HttpServletRequest request){
		String tableName = request.getSession().getAttribute("tableName") != null ? request.getSession().getAttribute("tableName").toString() : "";
		String username = (String)request.getSession().getAttribute("username");
		
		// 创建查询对象
		CheweiyuyueEntity queryEntity = new CheweiyuyueEntity();
		
		// 复制搜索条件
		queryEntity.setYuyuebianhao(cheweiyuyue.getYuyuebianhao());
		queryEntity.setChechangmingcheng(cheweiyuyue.getChechangmingcheng());
		queryEntity.setYuyuezhuangtai(cheweiyuyue.getYuyuezhuangtai());
		
		// 如果是"我的预约"页面，或者用户是普通用户，都只显示自己的预约记录
		if(myOnly || "yonghu".equals(tableName)) {
			queryEntity.setZhanghao(username);
		}
		
        EntityWrapper<CheweiyuyueEntity> ew = new EntityWrapper<CheweiyuyueEntity>();
                if(yuyueshizhangstart!=null) ew.ge("yuyueshizhang", yuyueshizhangstart);
                if(yuyueshizhangend!=null) ew.le("yuyueshizhang", yuyueshizhangend);

		MPUtil.likeOrEq(ew, queryEntity);
		
		PageUtils page = cheweiyuyueService.queryPage(params, MPUtil.sort(MPUtil.between(ew, params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,CheweiyuyueEntity cheweiyuyue, 
                @RequestParam(required = false) Double yuyueshizhangstart,
                @RequestParam(required = false) Double yuyueshizhangend,
		HttpServletRequest request){
        EntityWrapper<CheweiyuyueEntity> ew = new EntityWrapper<CheweiyuyueEntity>();
                if(yuyueshizhangstart!=null) ew.ge("yuyueshizhang", yuyueshizhangstart);
                if(yuyueshizhangend!=null) ew.le("yuyueshizhang", yuyueshizhangend);

		PageUtils page = cheweiyuyueService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, cheweiyuyue), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( CheweiyuyueEntity cheweiyuyue){
       	EntityWrapper<CheweiyuyueEntity> ew = new EntityWrapper<CheweiyuyueEntity>();
      	ew.allEq(MPUtil.allEQMapPre( cheweiyuyue, "cheweiyuyue")); 
        return R.ok().put("data", cheweiyuyueService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(CheweiyuyueEntity cheweiyuyue){
        EntityWrapper< CheweiyuyueEntity> ew = new EntityWrapper< CheweiyuyueEntity>();
 		ew.allEq(MPUtil.allEQMapPre( cheweiyuyue, "cheweiyuyue")); 
		CheweiyuyueView cheweiyuyueView =  cheweiyuyueService.selectView(ew);
		return R.ok("查询车位预约成功").put("data", cheweiyuyueView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        CheweiyuyueEntity cheweiyuyue = cheweiyuyueService.selectById(id);
        return R.ok().put("data", cheweiyuyue);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        CheweiyuyueEntity cheweiyuyue = cheweiyuyueService.selectById(id);
        return R.ok().put("data", cheweiyuyue);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    @Transactional
    public R save(@RequestBody CheweiyuyueEntity cheweiyuyue, HttpServletRequest request){
    	cheweiyuyue.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(cheweiyuyue);
        // 设置默认预约状态为"正常"
        if(cheweiyuyue.getYuyuezhuangtai() == null) {
            cheweiyuyue.setYuyuezhuangtai("正常");
        }
        cheweiyuyueService.insert(cheweiyuyue);
        
        // 更新停车场空车位数量
        try {
            // 根据车场id获取停车场信息
            TingchechangEntity tingchechang = tingchechangService.selectById(cheweiyuyue.getChechangbianhao());
            if (tingchechang != null) {
                // 空车位数减1
                Integer kongcheweishu = tingchechang.getKongcheweishu();
                // 如果kongcheweishu为null，初始化为cheweishuliang
                if (kongcheweishu == null) {
                    kongcheweishu = tingchechang.getCheweishuliang() != null ? tingchechang.getCheweishuliang() : 0;
                }
                if (kongcheweishu > 0) {
                    tingchechang.setKongcheweishu(kongcheweishu - 1);
                    tingchechangService.updateById(tingchechang);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    @Transactional
    public R add(@RequestBody CheweiyuyueEntity cheweiyuyue, HttpServletRequest request){
    	cheweiyuyue.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(cheweiyuyue);
        // 设置默认预约状态为"正常"
        if(cheweiyuyue.getYuyuezhuangtai() == null) {
            cheweiyuyue.setYuyuezhuangtai("正常");
        }
        cheweiyuyueService.insert(cheweiyuyue);
        
        // 更新停车场空车位数量
        try {
            // 根据车场id获取停车场信息
            TingchechangEntity tingchechang = tingchechangService.selectById(cheweiyuyue.getChechangbianhao());
            if (tingchechang != null) {
                // 空车位数减1
                Integer kongcheweishu = tingchechang.getKongcheweishu();
                // 如果kongcheweishu为null，初始化为cheweishuliang
                if (kongcheweishu == null) {
                    kongcheweishu = tingchechang.getCheweishuliang() != null ? tingchechang.getCheweishuliang() : 0;
                }
                if (kongcheweishu > 0) {
                    tingchechang.setKongcheweishu(kongcheweishu - 1);
                    tingchechangService.updateById(tingchechang);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return R.ok();
    }



    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody CheweiyuyueEntity cheweiyuyue, HttpServletRequest request){
        // 获取数据库中现有的记录
        CheweiyuyueEntity oldEntity = cheweiyuyueService.selectById(cheweiyuyue.getId());
        
        // 如果是从未支付变更为已支付，说明是出场/结算，需要恢复车位
        if (oldEntity != null && !"已支付".equals(oldEntity.getIspay()) && "已支付".equals(cheweiyuyue.getIspay())) {
            if (cheweiyuyue.getChechangbianhao() != null && !"".equals(cheweiyuyue.getChechangbianhao())) {
                try {
                    // 确保转换 ID 为 Long 类型
                    Long tingchechangId = Long.valueOf(cheweiyuyue.getChechangbianhao());
                    TingchechangEntity tingchechang = tingchechangService.selectById(tingchechangId);
                    if (tingchechang != null) {
                        Integer kongcheweishu = tingchechang.getKongcheweishu();
                        if (kongcheweishu == null) {
                            kongcheweishu = 0;
                        }
                        tingchechang.setKongcheweishu(kongcheweishu + 1);
                        tingchechangService.updateById(tingchechang);
                    }
                } catch (Exception e) {
                    // 如果不是数字 ID，尝试按编号查询
                    EntityWrapper<TingchechangEntity> ew = new EntityWrapper<>();
                    ew.eq("chechangbianhao", cheweiyuyue.getChechangbianhao());
                    TingchechangEntity tingchechang = tingchechangService.selectOne(ew);
                    if (tingchechang != null) {
                        Integer kongcheweishu = tingchechang.getKongcheweishu();
                        if (kongcheweishu == null) {
                            kongcheweishu = 0;
                        }
                        tingchechang.setKongcheweishu(kongcheweishu + 1);
                        tingchechangService.updateById(tingchechang);
                    }
                }
            }
        }
        
        cheweiyuyueService.updateById(cheweiyuyue);//全部更新
        return R.ok();
    }


    

    /**
     * 取消预约
     */
    @RequestMapping("/cancel")
    @Transactional
    public R cancel(@RequestBody Long[] ids, HttpServletRequest request){
        // 获取当前登录用户
        String tableName = request.getSession().getAttribute("tableName").toString();
        String username = (String) request.getSession().getAttribute("username");
        
        // 获取要取消的预约记录
        List<CheweiyuyueEntity> cheweiyuyueList = cheweiyuyueService.selectBatchIds(Arrays.asList(ids));
        
        // 验证取消权限
        for (CheweiyuyueEntity cheweiyuyue : cheweiyuyueList) {
            // 检查预约状态是否为正常
            if ("已取消".equals(cheweiyuyue.getYuyuezhuangtai())) {
                return R.error("该预约已经被取消");
            }
            
            // 检查权限：管理员可以取消所有预约，普通用户只能取消自己的
            if (tableName.equals("yonghu")) {
                if (!username.equals(cheweiyuyue.getZhanghao())) {
                    return R.error("只能取消自己的预约");
                }
            }
        }
        
        // 恢复停车场空车位数量
        try {
            for (CheweiyuyueEntity cheweiyuyue : cheweiyuyueList) {
                // 检查车场编号是否为空
                if (cheweiyuyue.getChechangbianhao() != null && !"".equals(cheweiyuyue.getChechangbianhao())) {
                        // 还原为与 save 方法一致的直接查询逻辑
                        TingchechangEntity tingchechang = null;
                        try {
                            tingchechang = tingchechangService.selectById(Long.valueOf(cheweiyuyue.getChechangbianhao()));
                        } catch (Exception e) {
                            EntityWrapper<TingchechangEntity> ew = new EntityWrapper<>();
                            ew.eq("chechangbianhao", cheweiyuyue.getChechangbianhao());
                            tingchechang = tingchechangService.selectOne(ew);
                        }
                        
                        if (tingchechang != null) {
                        // 空车位数加1
                        Integer kongcheweishu = tingchechang.getKongcheweishu();
                        if (kongcheweishu == null) {
                            kongcheweishu = 0;
                        }
                        tingchechang.setKongcheweishu(kongcheweishu + 1);
                        tingchechangService.updateById(tingchechang);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("车位恢复失败：" + e.getMessage());
        }
        
        // 将预约状态改为"已取消"
        for (Long id : ids) {
            CheweiyuyueEntity cheweiyuyue = new CheweiyuyueEntity();
            cheweiyuyue.setId(id);
            cheweiyuyue.setYuyuezhuangtai("已取消");
            cheweiyuyue.setIspay("已取消");
            cheweiyuyueService.updateById(cheweiyuyue);
        }
        
        return R.ok("取消预约成功");
    }
    
    /**
     * 删除
     */
    @RequestMapping("/delete")
    @Transactional
    public R delete(@RequestBody Long[] ids, HttpServletRequest request){
        // 获取要删除的预约记录
        List<CheweiyuyueEntity> cheweiyuyueList = cheweiyuyueService.selectBatchIds(Arrays.asList(ids));
        
        // 在删除之前，如果预约状态是"正常"，需要恢复空车位数
        try {
            for (CheweiyuyueEntity cheweiyuyue : cheweiyuyueList) {
                // 只有状态为"正常"的预约被删除时，才需要恢复车位
                if ("正常".equals(cheweiyuyue.getYuyuezhuangtai())) {
                    if (cheweiyuyue.getChechangbianhao() != null && !"".equals(cheweiyuyue.getChechangbianhao())) {
                        // 还原为与 save 方法一致的直接查询逻辑
                        TingchechangEntity tingchechang = null;
                        try {
                            tingchechang = tingchechangService.selectById(Long.valueOf(cheweiyuyue.getChechangbianhao()));
                        } catch (Exception e) {
                            EntityWrapper<TingchechangEntity> ew = new EntityWrapper<>();
                            ew.eq("chechangbianhao", cheweiyuyue.getChechangbianhao());
                            tingchechang = tingchechangService.selectOne(ew);
                        }
                        if (tingchechang != null) {
                            Integer kongcheweishu = tingchechang.getKongcheweishu();
                            if (kongcheweishu == null) {
                                kongcheweishu = 0;
                            }
                            tingchechang.setKongcheweishu(kongcheweishu + 1);
                            tingchechangService.updateById(tingchechang);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 这里不抛出异常，以免影响删除主流程，但记录错误
        }
        
        // 执行删除操作
        cheweiyuyueService.deleteBatchIds(Arrays.asList(ids));
        
        return R.ok("删除成功");
    }
    
    /**
     * 提醒接口
     */
	@RequestMapping("/remind/{columnName}/{type}")
	public R remindCount(@PathVariable("columnName") String columnName, HttpServletRequest request, 
						 @PathVariable("type") String type,@RequestParam Map<String, Object> map) {
		map.put("column", columnName);
		map.put("type", type);
		
		if(type.equals("2")) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Calendar c = Calendar.getInstance();
			Date remindStartDate = null;
			Date remindEndDate = null;
			if(map.get("remindstart")!=null) {
				Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
				c.setTime(new Date()); 
				c.add(Calendar.DAY_OF_MONTH,remindStart);
				remindStartDate = c.getTime();
				map.put("remindstart", sdf.format(remindStartDate));
			}
			if(map.get("remindend")!=null) {
				Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
				c.setTime(new Date());
				c.add(Calendar.DAY_OF_MONTH,remindEnd);
				remindEndDate = c.getTime();
				map.put("remindend", sdf.format(remindEndDate));
			}
		}
		
		Wrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<CheweiyuyueEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}

		String tableName = request.getSession().getAttribute("tableName").toString();
		if(tableName.equals("yonghu")) {
			wrapper.eq("zhanghao", (String)request.getSession().getAttribute("username"));
		}

		int count = cheweiyuyueService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	






    /**
     * （按值统计）
     */
    @RequestMapping("/value/{xColumnName}/{yColumnName}")
    public R value(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        EntityWrapper<CheweiyuyueEntity> ew = new EntityWrapper<CheweiyuyueEntity>();
		String tableName = request.getSession().getAttribute("tableName").toString();
		if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
		}
        List<Map<String, Object>> result = cheweiyuyueService.selectValue(params, ew);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    /**
     * （按值统计）时间统计类型
     */
    @RequestMapping("/value/{xColumnName}/{yColumnName}/{timeStatType}")
    public R valueDay(@PathVariable("yColumnName") String yColumnName, @PathVariable("xColumnName") String xColumnName, @PathVariable("timeStatType") String timeStatType,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("xColumn", xColumnName);
        params.put("yColumn", yColumnName);
        params.put("timeStatType", timeStatType);
        EntityWrapper<CheweiyuyueEntity> ew = new EntityWrapper<CheweiyuyueEntity>();
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
        }
        List<Map<String, Object>> result = cheweiyuyueService.selectTimeStatValue(params, ew);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }

    /**
     * 分组统计
     */
    @RequestMapping("/group/{columnName}")
    public R group(@PathVariable("columnName") String columnName,HttpServletRequest request) {
        Map<String, Object> params = new HashMap<String, Object>();
        params.put("column", columnName);
        EntityWrapper<CheweiyuyueEntity> ew = new EntityWrapper<CheweiyuyueEntity>();
        String tableName = request.getSession().getAttribute("tableName").toString();
        if(tableName.equals("yonghu")) {
            ew.eq("zhanghao", (String)request.getSession().getAttribute("username"));
        }
        List<Map<String, Object>> result = cheweiyuyueService.selectGroup(params, ew);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for(Map<String, Object> m : result) {
            for(String k : m.keySet()) {
                if(m.get(k) instanceof Date) {
                    m.put(k, sdf.format((Date)m.get(k)));
                }
            }
        }
        return R.ok().put("data", result);
    }






}
