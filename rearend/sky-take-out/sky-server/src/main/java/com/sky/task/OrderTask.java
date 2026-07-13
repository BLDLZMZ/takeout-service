package com.sky.task;


import com.sky.constant.MessageConstant;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    OrderMapper orderMapper;

    /**
     * 处理超时订单
     */
    @Scheduled(cron="0 * * * * ? ")
    public void processTimeOutOrder(){
        log.info("处理超时订单:{}", LocalDateTime.now());

        Integer status= Orders.PENDING_PAYMENT;
        LocalDateTime time=LocalDateTime.now().plusMinutes(-15);

        List<Orders> byStatusAndOrderTime = orderMapper.getByStatusAndOrderTime(status, time);

        if(byStatusAndOrderTime!=null && byStatusAndOrderTime.size()>0){
            for(Orders order:byStatusAndOrderTime){
                order.setStatus(Orders.CANCELLED);
                order.setCancelReason(MessageConstant.ORDER_TIME_OUT_NOPAY);
                order.setCancelTime(LocalDateTime.now());
                orderMapper.update(order);
            }
        }
    }


    @Scheduled(cron="0 0 1 * * ? ")
    public void processDeliveryOrder(){
        log.info("处理已完成的派送中订单:{}", LocalDateTime.now());

        Integer status= Orders.DELIVERY_IN_PROGRESS;
        LocalDateTime time=LocalDateTime.now().plusHours(-1);

        List<Orders> byStatusAndOrderTime = orderMapper.getByStatusAndOrderTime(status, time);

        if(byStatusAndOrderTime!=null && byStatusAndOrderTime.size()>0){
            for(Orders order:byStatusAndOrderTime){
                order.setStatus(Orders.COMPLETED);
                orderMapper.update(order);
            }
        }

    }
}
