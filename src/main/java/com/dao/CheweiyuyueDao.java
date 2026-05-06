package com.dao;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.mapper.BaseMapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;
import com.entity.CheweiyuyueEntity;
import com.entity.view.CheweiyuyueView;
import com.entity.vo.CheweiyuyueVO;


/**
 * 车位预约
 * 
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
public interface CheweiyuyueDao extends BaseMapper<CheweiyuyueEntity> {
	
	List<CheweiyuyueVO> selectListVO(@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);
	
	CheweiyuyueVO selectVO(@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);
	
	List<CheweiyuyueView> selectListView(@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);

	List<CheweiyuyueView> selectListView(Pagination page,@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);
	
	CheweiyuyueView selectView(@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);
	

    List<Map<String, Object>> selectValue(@Param("params") Map<String, Object> params,@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);

    List<Map<String, Object>> selectTimeStatValue(@Param("params") Map<String, Object> params,@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);

    List<Map<String, Object>> selectGroup(@Param("params") Map<String, Object> params,@Param("ew") Wrapper<CheweiyuyueEntity> wrapper);

    /**
     * 获取用户预约数量分布
     */
    List<Map<String, Object>> selectUserBookingCounts();



}
