package com.service;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.entity.TingchechangEntity;
import com.entity.view.TingchechangView;
import com.entity.vo.TingchechangVO;
import com.utils.PageUtils;


/**
 * 停车场
 *
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
public interface TingchechangService extends IService<TingchechangEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
    	List<TingchechangVO> selectListVO(Wrapper<TingchechangEntity> wrapper);
    	
    	TingchechangVO selectVO(@Param("ew") Wrapper<TingchechangEntity> wrapper);
    	
    	List<TingchechangView> selectListView(Wrapper<TingchechangEntity> wrapper);
    	
    	TingchechangView selectView(@Param("ew") Wrapper<TingchechangEntity> wrapper);
    	
    	PageUtils queryPage(Map<String, Object> params,Wrapper<TingchechangEntity> wrapper);
    	
    /**
     * 获取总车位数
     */
    int getTotalSpaces();
    
    /**
     * 获取所有停车场信息
     */
    List<Map<String, Object>> getAllParkingLots();

}

