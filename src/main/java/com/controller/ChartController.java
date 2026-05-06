package com.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.CheweiyuyueEntity;
import com.service.CheweiyuyueService;
import com.service.TingchechangService;
import com.utils.R;

/**
 * 图表数据接口
 * @author 
 * @email 
 * @date 2023-02-17 17:06:48
 */
@RestController
@RequestMapping("/chart")
public class ChartController {
    @Autowired
    private TingchechangService tingchechangService;
    
    @Autowired
    private CheweiyuyueService cheweiyuyueService;

    /**
     * 获取所有图表数据
     */
    @RequestMapping("/allData")
    public R getAllChartData() {
        Map<String, Object> data = new HashMap<>();
        
        // 1. 车位使用情况
        data.put("parkingUsage", getParkingUsageData());
        
        // 2. 预约趋势
        data.put("bookingTrend", getBookingTrendData());
        
        // 3. 收入统计
        data.put("incomeData", getIncomeData());
        
        // 4. 停车场使用率
        data.put("parkingLotUsage", getParkingLotUsageData());
        
        // 5. 用户预约分布
        data.put("userBookingDistribution", getUserBookingDistributionData());
        
        // 6. 停车场预约状态分布
        data.put("parkingStatusDistribution", getParkingStatusDistributionData());
        
        return R.ok().put("data", data);
    }

    /**
     * 车位使用情况数据
     */
    private Map<String, Object> getParkingUsageData() {
        // 获取总车位数
        int totalSpaces = tingchechangService.getTotalSpaces();
        
        // 获取当前有效的预约数量（未取消的预约）
        int usedSpaces = cheweiyuyueService.getValidBookings();
        int freeSpaces = totalSpaces - usedSpaces;
        
        Map<String, Object> data = new HashMap<>();
        data.put("title", "车位使用情况");
        data.put("totalSpaces", totalSpaces);
        data.put("usedSpaces", usedSpaces);
        data.put("freeSpaces", freeSpaces);
        data.put("usageRate", totalSpaces > 0 ? (double) usedSpaces / totalSpaces * 100 : 0);
        
        List<Map<String, Object>> seriesData = new ArrayList<>();
        Map<String, Object> usedSpaceMap = new HashMap<>();
        usedSpaceMap.put("value", usedSpaces);
        usedSpaceMap.put("name", "已使用");
        seriesData.add(usedSpaceMap);
        
        Map<String, Object> freeSpaceMap = new HashMap<>();
        freeSpaceMap.put("value", freeSpaces);
        freeSpaceMap.put("name", "空闲");
        seriesData.add(freeSpaceMap);
        data.put("seriesData", seriesData);
        
        return data;
    }

    /**
     * 预约趋势数据
     */
    private Map<String, Object> getBookingTrendData() {
        // 获取最近7天的日期
        List<String> dates = new ArrayList<>();
        List<Integer> bookingCounts = new ArrayList<>();
        
        // 计算最近7天的日期
        Calendar calendar = Calendar.getInstance();
        for (int i = 6; i >= 0; i--) {
            calendar.add(Calendar.DAY_OF_YEAR, -i);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            dates.add(sdf.format(calendar.getTime()));
            calendar.add(Calendar.DAY_OF_YEAR, i);
        }
        
        // 从数据库查询每天的预约数量
        for (String date : dates) {
            EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("DATE(addtime)", date);
            int count = cheweiyuyueService.selectCount(wrapper);
            bookingCounts.add(count);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("title", "预约趋势");
        data.put("xData", dates);
        data.put("seriesData", bookingCounts);
        
        return data;
    }

    /**
     * 收入统计数据
     */
    private Map<String, Object> getIncomeData() {
        // 获取最近6个月的月份
        List<String> months = new ArrayList<>();
        List<Double> incomes = new ArrayList<>();
        
        // 计算最近6个月的月份
        Calendar calendar = Calendar.getInstance();
        for (int i = 5; i >= 0; i--) {
            calendar.add(Calendar.MONTH, -i);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
            months.add(sdf.format(calendar.getTime()));
            calendar.add(Calendar.MONTH, i);
        }
        
        // 从数据库查询每月的收入
        for (String month : months) {
            EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("ispay", "已支付");
            wrapper.like("addtime", month);
            List<CheweiyuyueEntity> list = cheweiyuyueService.selectList(wrapper);
            double totalIncome = 0;
            for (CheweiyuyueEntity entity : list) {
                if (entity.getZongfeiyong() != null) {
                    totalIncome += entity.getZongfeiyong();
                }
            }
            incomes.add(totalIncome);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("title", "收入统计");
        data.put("xData", months);
        data.put("seriesData", incomes);
        
        return data;
    }

    /**
     * 停车场空车位数量数据
     */
    private Map<String, Object> getParkingLotUsageData() {
        // 获取所有停车场
        List<Map<String, Object>> parkingLots = tingchechangService.getAllParkingLots();
        
        List<String> parkingLotNames = new ArrayList<>();
        List<Integer> freeSpacesList = new ArrayList<>();
        
        // 直接从 tingchechang 表中获取空车位数量
        for (Map<String, Object> lot : parkingLots) {
            String chechangmingcheng = (String) lot.get("chechangmingcheng");
            String chechangId = String.valueOf(lot.get("id"));
            
            // 获取总车位数量
            Integer cheweishuliang = (Integer) lot.get("cheweishuliang");
            if (cheweishuliang == null) {
                cheweishuliang = 0;
            }
            
            // 动态计算该停车场当前被占用的车位数（排除已取消和已出场的预约）
            EntityWrapper<CheweiyuyueEntity> wrapper = new EntityWrapper<>();
            wrapper.eq("chechangbianhao", chechangId);
            wrapper.in("ispay", java.util.Arrays.asList("已预约", "已支付", "未支付")); // 包含各种可能的状态
            wrapper.notIn("yuyuezhuangtai", java.util.Arrays.asList("已取消", "已出场")); // 排除已失效的状态
            int usedCount = cheweiyuyueService.selectCount(wrapper);
            
            // 实时空车位数 = 总车位数 - 被占用的车位数
            int kongcheweishu = cheweishuliang - usedCount;
            if (kongcheweishu < 0) kongcheweishu = 0; // 防止出现负数
            
            parkingLotNames.add(chechangmingcheng);
            freeSpacesList.add(kongcheweishu);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("title", "停车场空车位数量");
        data.put("xData", parkingLotNames);
        data.put("seriesData", freeSpacesList);
        
        return data;
    }

    /**
     * 用户预约分布数据
     */
    private Map<String, Object> getUserBookingDistributionData() {
        // 获取用户预约数量
        List<Map<String, Object>> userBookings = cheweiyuyueService.getUserBookingCounts();
        
        List<String> userNames = new ArrayList<>();
        List<Integer> bookingCounts = new ArrayList<>();
        
        for (Map<String, Object> userBooking : userBookings) {
            userNames.add((String) userBooking.get("zhanghao"));
            // 修复 ClassCastException: Long cannot be cast to Integer
            Object countObj = userBooking.get("count");
            int count = 0;
            if (countObj != null) {
                count = Integer.parseInt(countObj.toString());
            }
            bookingCounts.add(count);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("title", "用户预约分布");
        data.put("xData", userNames);
        data.put("seriesData", bookingCounts);
        
        return data;
    }

    /**
     * 停车场预约状态分布数据
     */
    private Map<String, Object> getParkingStatusDistributionData() {
        // 获取所有停车场
        List<Map<String, Object>> parkingLots = tingchechangService.getAllParkingLots();
        
        List<String> parkingLotNames = new ArrayList<>();
        List<Integer> reservedCounts = new ArrayList<>();
        List<Integer> paidCounts = new ArrayList<>();
        List<Integer> canceledCounts = new ArrayList<>();
        
        for (Map<String, Object> lot : parkingLots) {
            String chechangmingcheng = (String) lot.get("chechangmingcheng");
            String chechangbianhao = (String) lot.get("chechangbianhao");
            
            // 获取该停车场的预约状态分布
            EntityWrapper<CheweiyuyueEntity> reservedWrapper = new EntityWrapper<>();
            reservedWrapper.eq("chechangbianhao", chechangbianhao);
            reservedWrapper.eq("ispay", "已预约");
            int reservedCount = cheweiyuyueService.selectCount(reservedWrapper);
            
            EntityWrapper<CheweiyuyueEntity> paidWrapper = new EntityWrapper<>();
            paidWrapper.eq("chechangbianhao", chechangbianhao);
            paidWrapper.eq("ispay", "已支付");
            int paidCount = cheweiyuyueService.selectCount(paidWrapper);
            
            EntityWrapper<CheweiyuyueEntity> canceledWrapper = new EntityWrapper<>();
            canceledWrapper.eq("chechangbianhao", chechangbianhao);
            canceledWrapper.eq("ispay", "已取消");
            int canceledCount = cheweiyuyueService.selectCount(canceledWrapper);
            
            parkingLotNames.add(chechangmingcheng);
            reservedCounts.add(reservedCount);
            paidCounts.add(paidCount);
            canceledCounts.add(canceledCount);
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("title", "停车场预约状态分布");
        data.put("xData", parkingLotNames);
        data.put("reservedData", reservedCounts);
        data.put("paidData", paidCounts);
        data.put("canceledData", canceledCounts);
        
        return data;
    }
}
