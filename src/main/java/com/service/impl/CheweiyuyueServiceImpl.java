package com.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.CheweiyuyueDao;
import com.entity.CheweiyuyueEntity;
import com.entity.view.CheweiyuyueView;
import com.entity.vo.CheweiyuyueVO;
import com.service.CheweiyuyueService;
import com.utils.PageUtils;
import com.utils.Query;

@Service("cheweiyuyueService")
public class CheweiyuyueServiceImpl extends ServiceImpl<CheweiyuyueDao, CheweiyuyueEntity> implements CheweiyuyueService {
	
	
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<CheweiyuyueEntity> page = this.selectPage(
                new Query<CheweiyuyueEntity>(params).getPage(),
                new EntityWrapper<CheweiyuyueEntity>()
        );
        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<CheweiyuyueEntity> wrapper) {
		  Page<CheweiyuyueView> page =new Query<CheweiyuyueView>(params).getPage();
        page.setRecords(baseMapper.selectListView(page,wrapper));
     	PageUtils pageUtil = new PageUtils(page);
     	return pageUtil;
  	}
    
    @Override
	public List<CheweiyuyueVO> selectListVO(Wrapper<CheweiyuyueEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public CheweiyuyueVO selectVO(Wrapper<CheweiyuyueEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<CheweiyuyueView> selectListView(Wrapper<CheweiyuyueEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public CheweiyuyueView selectView(Wrapper<CheweiyuyueEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}

    @Override
    public List<Map<String, Object>> selectValue(Map<String, Object> params, Wrapper<CheweiyuyueEntity> wrapper) {
        return baseMapper.selectValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params, Wrapper<CheweiyuyueEntity> wrapper) {
        return baseMapper.selectTimeStatValue(params, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectGroup(Map<String, Object> params, Wrapper<CheweiyuyueEntity> wrapper) {
        return baseMapper.selectGroup(params, wrapper);
    }

	@Override
	public int getUsedSpaces() {
		// 获取当前已预约和已支付的预约数量（即已使用的车位）
		EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
		wrapper.in("ispay", Arrays.asList("已预约", "已支付"));
		// 这里可以根据实际业务逻辑添加时间条件，比如只统计当前时间段的预约
		return this.selectCount(wrapper);
	}

	@Override
	public int getUsedSpacesByParkingLot(String chechangbianhao) {
		// 根据停车场编号获取已预约和已支付且未取消的预约数量
		EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
		wrapper.eq("chechangbianhao", chechangbianhao);
		wrapper.in("ispay", Arrays.asList("已预约", "已支付"));
		wrapper.ne("yuyuezhuangtai", "已取消"); // 排除已取消的预约
		return this.selectCount(wrapper);
	}

	@Override
	public List<Map<String, Object>> getUserBookingCounts() {
		// 获取用户预约数量分布
		return baseMapper.selectUserBookingCounts();
	}

	@Override
	public int getValidBookings() {
		// 获取当前有效的预约数量（排除已取消和已出场的预约）
		EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
		wrapper.notIn("yuyuezhuangtai", Arrays.asList("已取消", "已出场"));
		return this.selectCount(wrapper);
	}

	@Override
	public int getValidBookingsByParkingLot(String chechangbianhao) {
		// 根据停车场编号获取有效的预约数量（排除已取消和已出场的预约）
		EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
		wrapper.eq("chechangbianhao", chechangbianhao);
		wrapper.notIn("yuyuezhuangtai", Arrays.asList("已取消", "已出场"));
		return this.selectCount(wrapper);
	}




}
