package com.sky.task;

import com.alibaba.fastjson.JSON;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.websocket.WebSocketServer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class WebSocketTask {
    @Autowired
    private WebSocketServer webSocketServer;
    @Autowired
    private OrderMapper orderMapper;



//    /**
//     * 通过WebSocket每隔5秒向商家发送来单提醒
//     */
//    @Scheduled(cron = "0/10 * * * * ?")
//    public void sendMessageToClient() {
//        List<Orders> orders = orderMapper.getOrdersWithStatus(Orders.TO_BE_CONFIRMED);
//
//        if(orders != null && orders.size() > 0) {
//            for (Orders order : orders) {
//                Map map=new HashMap();
//                map.put("type",1);
//                map.put("orderId",order.getId());
//                map.put("content","订单号："+order.getNumber());
//
//                String jsonString = JSON.toJSONString(map);
//                webSocketServer.sendToAllClient(jsonString);
//            }
//        }
//    }
}
