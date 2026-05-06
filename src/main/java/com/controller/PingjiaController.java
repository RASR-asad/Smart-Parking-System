package com.controller;

import java.util.Arrays;
import java.util.Date;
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
import com.entity.PingjiaEntity;
import com.entity.TokenEntity;
import com.service.PingjiaService;
import com.service.TokenService;
import com.utils.MPUtil;
import com.utils.PageUtils;
import com.utils.R;

/**
 * 停车场评价
 * 后端接口
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
@RestController
@RequestMapping("/pingjia")
public class PingjiaController {
    @Autowired
    private PingjiaService pingjiaService;
    
    @Autowired
    private TokenService tokenService;


    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,PingjiaEntity pingjia,
		HttpServletRequest request){
        EntityWrapper<PingjiaEntity> ew = new EntityWrapper<PingjiaEntity>();
        ew.allEq(MPUtil.allEQMapPre( pingjia, "pingjia"));

		PageUtils page = pingjiaService.queryPage(params);

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,PingjiaEntity pingjia, 
		HttpServletRequest request){
        EntityWrapper<PingjiaEntity> ew = new EntityWrapper<PingjiaEntity>();
        ew.allEq(MPUtil.allEQMapPre( pingjia, "pingjia"));

		PageUtils page = pingjiaService.queryPage(params);
        return R.ok().put("data", page);
    }


    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        PingjiaEntity pingjia = pingjiaService.selectById(id);
        return R.ok().put("data", pingjia);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        PingjiaEntity pingjia = pingjiaService.selectById(id);
        return R.ok().put("data", pingjia);
    }
    
    /**
     * 按停车场ID获取评价列表
     */
	@IgnoreAuth
    @RequestMapping("/bychechang/{chechangid}")
    public R byChechang(@PathVariable("chechangid") Long chechangid){
        EntityWrapper<PingjiaEntity> ew = new EntityWrapper<PingjiaEntity>();
        ew.eq("chechangid", chechangid);
        ew.orderBy("pingjiashijian", false);
        List<PingjiaEntity> list = pingjiaService.selectList(ew);
        return R.ok().put("data", list);
    }

    /**
     * 后端保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody PingjiaEntity pingjia, HttpServletRequest request){
     	pingjia.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
     	//ValidatorUtils.validateEntity(pingjia);
        pingjiaService.insert(pingjia);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    public R add(@RequestBody PingjiaEntity pingjia, HttpServletRequest request){
      	// 敏感词检查
        if (com.utils.SensitiveWordsUtil.containsSensitiveWord(pingjia.getNeirong())) {
            String word = com.utils.SensitiveWordsUtil.getSensitiveWord(pingjia.getNeirong());
            return R.error("评论包含敏感词: " + word + "，请修改后重试");
        }
        
      	pingjia.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
      	// 自动设置评价时间
      	pingjia.setPingjiashijian(new Date());
      	//ValidatorUtils.validateEntity(pingjia);
        pingjiaService.insert(pingjia);
        return R.ok();
    }


    /**
     * 修改
     */
    @RequestMapping("/update")
    @Transactional
    public R update(@RequestBody PingjiaEntity pingjia, HttpServletRequest request){
        //ValidatorUtils.validateEntity(pingjia);
        pingjiaService.updateById(pingjia);//全部更新
        return R.ok();
    }


    

    /**
     * 删除
     * 用户只能删除自己的评论，管理员可以删除所有人的评论
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids, HttpServletRequest request){
        // 从token中获取当前用户信息
        String token = request.getHeader("Token");
        if(token == null) {
            return R.error(401, "请先登录");
        }
        
        TokenEntity tokenEntity = tokenService.getTokenEntity(token);
        if(tokenEntity == null) {
            return R.error(401, "请先登录");
        }
        
        String currentUsername = tokenEntity.getUsername();
        String currentRole = tokenEntity.getRole();
        
        // 遍历所有要删除的评论ID
        for(Long id : ids) {
            PingjiaEntity pingjia = pingjiaService.selectById(id);
            if(pingjia == null) {
                continue; // 评论不存在，跳过
            }
            
            // 检查权限：管理员可以删除所有评论，普通用户只能删除自己的评论
            if(!"管理员".equals(currentRole) && !currentUsername.equals(pingjia.getZhanghao())) {
                return R.error(403, "无权删除他人评论");
            }
        }
        
        pingjiaService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
	








}
