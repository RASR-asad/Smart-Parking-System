package com.service;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.entity.CheweiyuyueEntity;
import com.entity.view.CheweiyuyueView;
import com.entity.vo.CheweiyuyueVO;
import com.utils.PageUtils;


/**
 * 车位预约
 *
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
public interface CheweiyuyueService extends IService<CheweiyuyueEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
    	List<CheweiyuyueVO> selectListVO(Wrapper<CheweiyuyueEntity> wrapper);
    	
    	CheweiyuyueVO selectVO(@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);
    	
    	List<CheweiyuyueView> selectListView(Wrapper<CheweiyuyueEntity> wrapper);
    	
    	CheweiyuyueView selectView(@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);
    	
    	PageUtils queryPage(Map<String, Object> params,Wrapper<CheweiyuyueEntity> wrapper);
    	

    List<Map<String, Object>> selectValue(Map<String, Object> params,Wrapper<CheweiyuyueEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(Map<String, Object> params,Wrapper<CheweiyuyueEntity> wrapper);

    List<Map<String, Object>> selectGroup(Map<String, Object> params,Wrapper<CheweiyuyueEntity> wrapper);

    /**
     * 获取当前已使用的车位数
     */
    int getUsedSpaces();
    
    /**
     * 根据停车场编号获取已使用的车位数
     */
    int getUsedSpacesByParkingLot(String chechangbianhao);
    
    /**
     * 获取用户预约数量分布
     */
    List<Map<String, Object>> getUserBookingCounts();

    /**
     * 获取当前有效的预约数量（未取消的预约）
     */
    int getValidBookings();
    
    /**
     * 根据停车场编号获取有效的预约数量
     */
    int getValidBookingsByParkingLot(String chechangbianhao);



}

