package com.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.TingchechangDao;
import com.entity.TingchechangEntity;
import com.entity.view.TingchechangView;
import com.entity.vo.TingchechangVO;
import com.service.TingchechangService;
import com.utils.PageUtils;
import com.utils.Query;

@Service("tingchechangService")
public class TingchechangServiceImpl extends ServiceImpl<TingchechangDao, TingchechangEntity> implements TingchechangService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<TingchechangEntity> page = this.selectPage(
                new Query<TingchechangEntity>(params).getPage(),
                new EntityWrapper<TingchechangEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<TingchechangEntity> wrapper) {
		  Page<TingchechangView> page =new Query<TingchechangView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page,wrapper));
     	PageUtils pageUtil = new PageUtils(page);
     	return pageUtil;
  	}
    
    @Override
	public List<TingchechangVO> selectListVO(Wrapper<TingchechangEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public TingchechangVO selectVO(Wrapper<TingchechangEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<TingchechangView> selectListView(Wrapper<TingchechangEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public TingchechangView selectView(Wrapper<TingchechangEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}

	@Override
	public int getTotalSpaces() {
		// 从数据库获取所有停车场的车位数之和
		List<TingchechangEntity> list = this.selectList(null);
		int total = 0;
		for (TingchechangEntity entity : list) {
			total += entity.getCheweishuliang() != null ? entity.getCheweishuliang() : 0;
		}
		return total;
	}

	@Override
	public List<Map<String, Object>> getAllParkingLots() {
		// 从数据库获取所有停车场信息
		List<TingchechangEntity> list = this.selectList(null);
		List<Map<String, Object>> result = new ArrayList<>();
		
		for (TingchechangEntity entity : list) {
			Map<String, Object> map = new HashMap<>();
			map.put("id", entity.getId());
			map.put("chechangbianhao", entity.getChechangbianhao());
			map.put("chechangmingcheng", entity.getChechangmingcheng());
			map.put("cheweishuliang", entity.getCheweishuliang());
			map.put("kongcheweishu", entity.getKongcheweishu());
			result.add(map);
		}
		
		return result;
	}


}
