package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.util.StringUtil;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 营业额统计
     * @param begin
     * @param end
     * @return
     */
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> list = new ArrayList<>();
        List<Double> turnoverList1=new ArrayList<>();

        list.add(begin);

        while(!begin.equals(end)){
            begin=begin.plusDays(1);
            list.add(begin);
        }
        String dateList= StringUtil.join(",",list);

        for (LocalDate localDate : list) {
            LocalDateTime beginTime = LocalDateTime.of(localDate, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(localDate, LocalTime.MAX);
            Map map=new HashMap();
            map.put("beginTime",beginTime);
            map.put("endTime",endTime);
            map.put("status", Orders.COMPLETED);

            Double turnover=orderMapper.getTurnoverByTime(map);
            turnover=(turnover==null)?0.0:turnover;

            turnoverList1.add(turnover);
        }
        String turnoverList= StringUtil.join(",",turnoverList1);

        return TurnoverReportVO.builder()
                .dateList(dateList)
                .turnoverList(turnoverList)
                .build();
    }

    /**
     * 用户统计
     * @param begin
     * @param end
     * @return
     */
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> datelist1=new ArrayList<LocalDate>();
        List<Integer> totalUserList1=new ArrayList<Integer>();
        List<Integer> newUserList1=new ArrayList<Integer>();

        datelist1.add(begin);
        while(!begin.equals(end)){
            begin=begin.plusDays(1);
            datelist1.add(begin);
        }

        for (LocalDate date : datelist1) {
            LocalDateTime beginTime=LocalDateTime.of(date,LocalTime.MIN);
            LocalDateTime endTime=LocalDateTime.of(date,LocalTime.MAX);
            Map map=new HashMap();
            map.put("endTime",endTime);

            Integer totalUser= userMapper.countUser(map);
            totalUser=(totalUser==null)?0:totalUser;
            totalUserList1.add(totalUser);

            map.put("beginTime",beginTime);
            Integer newUser= userMapper.countUser(map);
            newUser=(newUser==null)?0:newUser;
            newUserList1.add(newUser);
        }
        String dateList= StringUtil.join(",",datelist1);
        String totalUserList=StringUtil.join(",",totalUserList1);
        String newUserList=StringUtil.join(",",newUserList1);

        return UserReportVO.builder()
                .dateList(dateList)
                .totalUserList(totalUserList)
                .newUserList(newUserList)
                .build();
    }


    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> datelist1=new ArrayList<>();
        List<Integer> totalOrderCountList=new ArrayList<>();
        List<Integer> validOrderCountList=new ArrayList<>();
        Integer totalOrderCount=0;
        Integer validOrderCount=0;

        datelist1.add(begin);
        while(!begin.equals(end)){
            begin=begin.plusDays(1);
            datelist1.add(begin);
        }

        for (LocalDate date : datelist1) {
            LocalDateTime beginTime=LocalDateTime.of(date,LocalTime.MIN);
            LocalDateTime endTime=LocalDateTime.of(date,LocalTime.MAX);

            Map map=new HashMap();

            map.put("beginTime",beginTime);
            map.put("endTime",endTime);
            Integer totalOrder = orderMapper.countOrder(map);
            totalOrder=(totalOrder==null)?0:totalOrder;
            totalOrderCount+=totalOrder;
            totalOrderCountList.add(totalOrder);

            map.put("status",Orders.COMPLETED);
            Integer validOrder = orderMapper.countOrder(map);
            validOrder=(validOrder==null)?0:validOrder;
            validOrderCount+=validOrder;
            validOrderCountList.add(validOrder);
        }


        String dateList= StringUtil.join(",",datelist1);
        String totalOrderCountString= StringUtil.join(",",totalOrderCountList);
        String validOrderCountString= StringUtil.join(",",validOrderCountList);
        Double orderCompletionRate=0.0;
        if(totalOrderCount!=0){
            orderCompletionRate=validOrderCount.doubleValue()/totalOrderCount;
        }

//        利用stream流来遍历集合来算总数
//        totalOrderCount=totalOrderCountList.stream().reduce(Integer::sum).get();
//        validOrderCount=validOrderCountList.stream().reduce(Integer::sum).get();
        return OrderReportVO.builder()
                .dateList(dateList)
                .orderCountList(totalOrderCountString)
                .validOrderCountList(validOrderCountString)
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 统计菜品销售排行t10
     * @param begin
     * @param end
     * @return
     */
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime=LocalDateTime.of(begin,LocalTime.MIN);
        LocalDateTime endTime=LocalDateTime.of(end,LocalTime.MAX);

        List<GoodsSalesDTO> goodsSales = orderMapper.getSalesTop10(beginTime, endTime);

        List<String> names = goodsSales.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        List<Integer> numbers = goodsSales.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());

        String nameList = StringUtils.join(names, ",");
        String numberList = StringUtils.join(numbers, ",");

        return SalesTop10ReportVO.builder()
                .numberList(numberList)
                .nameList(nameList)
                .build();
    }

    /**
     * 导出运营数据报表
     * @param httpServletResponse
     */
    public void exportBusinessData(HttpServletResponse httpServletResponse) {
        LocalDate beginDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now().minusDays(1);

        //查询概览数据
        BusinessDataVO businessDataVO = workspaceService.getBusinessData(LocalDateTime.of(beginDate, LocalTime.MIN), LocalDateTime.of(endDate, LocalTime.MAX));

        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        try {
            //创建基于模板的excel表格
            XSSFWorkbook excel = new XSSFWorkbook(inputStream);
            XSSFSheet sheet = excel.getSheetAt(0);

            //开始填充数据
            sheet.getRow(1).getCell(1).setCellValue("时间："+beginDate+"-"+endDate);

            //填充概览数据
            XSSFRow row4 = sheet.getRow(3);
            row4.getCell(2).setCellValue(businessDataVO.getTurnover());
            row4.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
            row4.getCell(6).setCellValue(businessDataVO.getNewUsers());
            XSSFRow row5 = sheet.getRow(4);
            row5.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
            row5.getCell(2).setCellValue(businessDataVO.getUnitPrice());

            //填充明细数据
            for(int i=0;i<30;i++){
                LocalDate localDate = beginDate.plusDays(1+i);
                BusinessDataVO businessDataVO1 = workspaceService.getBusinessData
                        (LocalDateTime.of(localDate, LocalTime.MIN),
                        LocalDateTime.of(localDate, LocalTime.MAX));
                XSSFRow row = sheet.getRow(i+7);
                row.getCell(1).setCellValue(localDate.toString());
                row.getCell(2).setCellValue(businessDataVO1.getTurnover());
                row.getCell(3).setCellValue(businessDataVO1.getValidOrderCount());
                row.getCell(4).setCellValue(businessDataVO1.getOrderCompletionRate());
                row.getCell(5).setCellValue(businessDataVO1.getUnitPrice());
                row.getCell(6).setCellValue(businessDataVO1.getNewUsers());
            }

            ServletOutputStream outputStream = httpServletResponse.getOutputStream();
            excel.write(outputStream);

            excel.close();
            outputStream.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
