package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 员工管理
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
@Tag(name = "员工管理相关接口")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;



/**
 * 员工登录接口
 * @PostMapping("/login") 表示这是一个HTTP POST请求，映射到"/login"路径
 * @Operation(summary = "员工登录") 是Swagger注解，表示该接口的功能描述为"员工登录"
 * @param employeeLoginDTO 员工登录的数据传输对象，包含登录所需信息
 * @return 返回一个Result对象，其中包含EmployeeLoginVO数据，表示登录结果和相关信息
 */
    @PostMapping("/login")
    @Operation(summary = "员工登录")
    public Result<EmployeeLoginVO> login(@RequestBody EmployeeLoginDTO employeeLoginDTO) {
    // 记录员工登录的日志信息，输出登录请求的参数
    // 调用员工服务层的登录方法，验证登录信息
        log.info("员工登录：{}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //登录成功后，生成jwt令牌
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }



/**
 * 处理员工登出请求的接口方法
 * 使用@PostMapping注解指定请求方式为POST，请求路径为"/logout"
 * 使用@ApiOperation注解标注接口功能为"员工登出"
 *
 * @return 返回一个Result对象，包含登出操作的结果信息
 */
    @PostMapping("/logout")
    @Operation(summary = "员工登出")
    public Result<String> logout() {
    // 调用Result.success()方法返回一个成功的响应结果
        return Result.success();
    }



/**
 * 新增员工的接口方法
 * 使用@PostMapping注解映射HTTP POST请求
 * 使用@ApiOperation注解标注接口功能为"新增员工"
 *
 * @param employeeDTO 员工数据传输对象，包含新增员工的各项信息
 * @return 返回一个Result对象，表示操作成功状态
 */
    @PostMapping
    @Operation(summary = "新增员工")
    public Result save(@RequestBody EmployeeDTO employeeDTO){
    // 记录日志，输出新增员工的信息
        log.info("新增员工：{}", employeeDTO);
    // 调用业务层的save方法，处理新增员工的业务逻辑
        employeeService.save(employeeDTO);

    // 返回操作成功的结果
        return Result.success();
    }


/**
 * 分页查询员工接口
 * @param employeePageQueryDTO 员工分页查询条件封装对象
 * @return 返回分页查询结果，包含员工数据列表和分页信息
 */
    @GetMapping("/page")
    @Operation(summary = "分页查询员工")  // Swagger API注解，用于接口文档说明
    public Result<PageResult> page(EmployeePageQueryDTO employeePageQueryDTO){
    // 打印分页查询员工请求的参数信息
        log.info("分页查询员工：{}", employeePageQueryDTO);
    // 调用服务层方法执行分页查询逻辑
    // 返回成功结果，包含分页数据
        PageResult pageResult=employeeService.pageQuery(employeePageQueryDTO);
        return Result.success(pageResult);
    }

    /**
     * 根据id查询员工信息
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @Operation(summary = "启用禁用员工账号")
    public Result strartOrStop(@PathVariable("status") Integer status,long id){
        log.info("启用禁用员工账号：{}，{}",status ,id);
        employeeService.strartOrStop(status,id);
        return Result.success();
    }


    /**
     * 根据id查询员工信息
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询员工信息")
    public Result <Employee> getById(@PathVariable long id){
        Employee employee=employeeService.getById(id);
        return Result.success(employee);
    }

    /**
     *
     * 修改员工信息
     * @param employeeDTO
     * @return
     */
    @PutMapping
    @Operation(summary = "修改员工信息")
    public Result update(@RequestBody EmployeeDTO employeeDTO){
        log.info("修改员工信息：{}",employeeDTO);
        employeeService.update(employeeDTO);
        return Result.success();
    }
}
