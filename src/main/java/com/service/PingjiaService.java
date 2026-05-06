package com.service;

import java.util.Map;

import com.baomidou.mybatisplus.service.IService;
import com.entity.PingjiaEntity;
import com.utils.PageUtils;

/**
 * 停车场评价
 * 服务接口
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
public interface PingjiaService extends IService<PingjiaEntity> {

    PageUtils queryPage(Map<String, Object> params);

}
