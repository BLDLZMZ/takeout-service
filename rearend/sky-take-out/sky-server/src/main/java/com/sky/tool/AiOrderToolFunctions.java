package com.sky.tool;

import com.alibaba.fastjson.JSON;
import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.*;
import com.sky.result.Result;
import com.sky.service.*;
import com.sky.vo.OrderSubmitVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 点餐助手的工具函数集合。
 * 每个方法会被 Spring AI 注册为 DeepSeek 可调用的 Function。
 */
@Slf4j
@Component
public class AiOrderToolFunctions {

    public static final String SHOP_STATUS_KEY = "SHOP_STATUS";

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private DishService dishService;
    @Autowired
    private SetmealService setmealService;
    @Autowired
    private ShoppingCartService shoppingCartService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private AddressBookService addressBookService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // ────────────────── 菜单浏览 ──────────────────

    /** 查询菜品和套餐分类 */
    public String queryCategories() {
        List<Category> list = categoryService.list(1); // type=1 菜品, type=2 套餐
        List<Category> both = categoryService.list(2);
        list.addAll(both);
        return JSON.toJSONString(list.stream()
                .map(c -> Map.of("id", c.getId(), "name", c.getName(), "type", c.getType()))
                .collect(Collectors.toList()));
    }

    /** 按分类或关键词搜索菜品 */
    public String queryDishes(Long categoryId, String keyword) {
        List<Dish> dishes;
        if (categoryId != null) {
            dishes = dishService.list(categoryId);
        } else {
            // 按关键词模糊搜索：遍历所有启用菜品
            // 这里简化处理：查全部启用菜品后过滤
            dishes = new ArrayList<>();
            List<Category> cats = categoryService.list(1);
            for (Category c : cats) {
                dishes.addAll(dishService.list(c.getId()));
            }
        }
        if (keyword != null && !keyword.isBlank()) {
            dishes = dishes.stream()
                    .filter(d -> d.getName().contains(keyword) ||
                            (d.getDescription() != null && d.getDescription().contains(keyword)))
                    .collect(Collectors.toList());
        }
        return JSON.toJSONString(dishes.stream()
                .map(d -> Map.of("id", d.getId(), "name", d.getName(),
                        "price", d.getPrice(), "description", d.getDescription() != null ? d.getDescription() : "",
                        "image", d.getImage() != null ? d.getImage() : ""))
                .collect(Collectors.toList()));
    }

    /** 按分类或关键词搜索套餐 */
    public String querySetmeals(Long categoryId, String keyword) {
        List<Setmeal> setmeals;
        if (categoryId != null) {
            Setmeal s = new Setmeal();
            s.setCategoryId(categoryId);
            setmeals = setmealService.list(s);
        } else {
            setmeals = new ArrayList<>();
            List<Category> cats = categoryService.list(2);
            for (Category c : cats) {
                Setmeal s = new Setmeal();
                s.setCategoryId(c.getId());
                setmeals.addAll(setmealService.list(s));
            }
        }
        if (keyword != null && !keyword.isBlank()) {
            setmeals = setmeals.stream()
                    .filter(s -> s.getName().contains(keyword) ||
                            (s.getDescription() != null && s.getDescription().contains(keyword)))
                    .collect(Collectors.toList());
        }
        return JSON.toJSONString(setmeals.stream()
                .map(s -> Map.of("id", s.getId(), "name", s.getName(),
                        "price", s.getPrice(), "description", s.getDescription() != null ? s.getDescription() : "",
                        "image", s.getImage() != null ? s.getImage() : ""))
                .collect(Collectors.toList()));
    }

    // ────────────────── 购物车操作 ──────────────────

    /** 添加菜品或套餐到购物车 */
    public String addToCart(Long dishId, Long setmealId, String dishFlavor, Integer quantity) {
        ShoppingCartDTO dto = new ShoppingCartDTO();
        dto.setDishId(dishId);
        dto.setSetmealId(setmealId);
        dto.setDishFlavor(dishFlavor);
        int qty = quantity != null ? quantity : 1;
        for (int i = 0; i < qty; i++) {
            shoppingCartService.add(dto);
        }
        return "已成功添加 " + qty + " 份到购物车";
    }

    /** 查看购物车 */
    public String viewCart() {
        List<ShoppingCart> cart = shoppingCartService.showShoppingCart();
        if (cart.isEmpty()) {
            return "购物车为空";
        }
        BigDecimal total = cart.stream()
                .map(c -> c.getAmount().multiply(BigDecimal.valueOf(c.getNumber())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return JSON.toJSONString(Map.of(
                "items", cart,
                "totalAmount", total,
                "totalCount", cart.stream().mapToInt(ShoppingCart::getNumber).sum()
        ));
    }

    /** 清空购物车 */
    public String clearCart() {
        shoppingCartService.clean();
        return "购物车已清空";
    }

    // ────────────────── 订单操作 ──────────────────

    /** 提交订单 */
    public String submitOrder(Long addressBookId, Integer payMethod, String remark) {
        OrdersSubmitDTO dto = new OrdersSubmitDTO();
        dto.setAddressBookId(addressBookId);
        dto.setPayMethod(payMethod != null ? payMethod : 1); // 默认微信支付
        dto.setRemark(remark != null ? remark : "");

        try {
            OrderSubmitVO result = orderService.submitOrder(dto);
            return JSON.toJSONString(Map.of(
                    "orderId", result.getId(),
                    "orderNumber", result.getOrderNumber(),
                    "amount", result.getOrderAmount(),
                    "status", "待付款"
            ));
        } catch (Exception e) {
            return "下单失败：" + e.getMessage();
        }
    }

    /** 查看历史订单 */
    public String queryOrders(Integer status) {
        int page = 1;
        int pageSize = 10;
        try {
            var pageResult = orderService.pageQuery4User(page, pageSize, status);
            return JSON.toJSONString(pageResult.getRecords());
        } catch (Exception e) {
            return "查询订单失败：" + e.getMessage();
        }
    }

    /** 查询订单详情 */
    public String queryOrderDetail(Long orderId) {
        try {
            var detail = orderService.details(orderId);
            return JSON.toJSONString(detail);
        } catch (Exception e) {
            return "查询订单详情失败：" + e.getMessage();
        }
    }

    /** 取消订单 */
    public String cancelOrder(Long orderId) {
        try {
            orderService.cancel(orderId);
            return "订单 " + orderId + " 已取消";
        } catch (Exception e) {
            return "取消订单失败：" + e.getMessage();
        }
    }

    /** 再来一单 */
    public String repeatOrder(Long orderId) {
        try {
            orderService.repetition(orderId);
            return "已将订单 " + orderId + " 中的菜品加入购物车";
        } catch (Exception e) {
            return "再来一单失败：" + e.getMessage();
        }
    }

    // ────────────────── 店铺信息 ──────────────────

    // ────────────────── 用户信息（下单前自动获取） ──────────────────

    /** 获取用户收货地址列表 */
    public String getUserAddresses() {
        AddressBook ab = new AddressBook();
        ab.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookService.list(ab);
        if (list.isEmpty()) {
            return "用户暂无收货地址，需要先去小程序中设置地址";
        }
        // 返回默认地址或第一个地址
        AddressBook addr = list.stream()
                .filter(a -> a.getIsDefault() != null && a.getIsDefault() == 1)
                .findFirst()
                .orElse(list.get(0));
        return JSON.toJSONString(Map.of(
                "id", addr.getId(),
                "consignee", addr.getConsignee() != null ? addr.getConsignee() : "",
                "phone", addr.getPhone() != null ? addr.getPhone() : "",
                "address", (addr.getProvinceName() != null ? addr.getProvinceName() : "") +
                        (addr.getCityName() != null ? addr.getCityName() : "") +
                        (addr.getDistrictName() != null ? addr.getDistrictName() : "") +
                        (addr.getDetail() != null ? addr.getDetail() : ""),
                "sex", addr.getSex() != null ? addr.getSex() : "",
                "label", addr.getLabel() != null ? addr.getLabel() : ""
        ));
    }

    // ────────────────── 店铺信息 ──────────────────

    /** 查询店铺营业状态 */
    public String getShopStatus() {
        Integer status = (Integer) redisTemplate.opsForValue().get(SHOP_STATUS_KEY);
        boolean open = status != null && status == 1;
        return open ? "店铺正在营业中，欢迎点餐！" : "店铺当前已休息，暂时无法下单。";
    }
}
