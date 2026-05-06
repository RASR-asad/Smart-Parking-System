package com.service.impl;

import java.util.Map;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.dao.PingjiaDao;
import com.entity.PingjiaEntity;
import com.service.PingjiaService;
import com.utils.PageUtils;
import com.utils.Query;


/**
 * 停车场评价
 * 服务实现类
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
@Service("pingjiaService")
public class PingjiaServiceImpl extends ServiceImpl<PingjiaDao, PingjiaEntity> implements PingjiaService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<PingjiaEntity> page = this.selectPage(
                new Query<PingjiaEntity>(params).getPage(),
                new EntityWrapper<PingjiaEntity>()
        );

        return new PageUtils(page);
    }

}
