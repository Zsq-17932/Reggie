package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.Random;

/**
 * 用户端（C 端顾客）登录
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    private static final Random RANDOM = new Random();

    /**
     * 练习 1：发送手机短信验证码（真随机 6 位，且不返回给前端）
     * <p>
     * 真实项目里调用短信服务商接口；教学项目不真实发送，
     * 验证码只打印到 IDEA 控制台，前端必须人工去控制台看。
     */
    @PostMapping("/sendMsg")
    public R<String> sendMsg(@RequestBody User user, HttpSession session) {
        String phone = user.getPhone();
        if (!StringUtils.hasText(phone)) {
            return R.error("手机号不能为空");
        }

        // 生成 6 位随机验证码，例如 042837
        String code = String.format("%06d", RANDOM.nextInt(1000000));
        log.info("========== 短信验证码 ==========  手机号 {} -> {}", phone, code);

        // 存到 Session，key 用手机号，登录时比对
        session.setAttribute(phone, code);

        // 注意：这里不再把验证码返回给前端（防止有人直接看响应就登录）
        return R.success("短信发送成功，请查看 IDEA 控制台获取验证码");
    }

    /**
     * 登录
     * 请求体：{"phone":"13800138000","code":"123456"}
     * 手机号在用户表中不存在时自动注册
     */
    @PostMapping("/login")
    public R<User> login(@RequestBody Map<String, String> map, HttpSession session) {
        String phone = map.get("phone");
        String code = map.get("code");
        if (!StringUtils.hasText(phone) || !StringUtils.hasText(code)) {
            return R.error("手机号和验证码不能为空");
        }

        Object sessionCode = session.getAttribute(phone);
        if (sessionCode == null) {
            return R.error("验证码已失效，请重新获取");
        }
        if (!sessionCode.toString().equals(code)) {
            return R.error("验证码错误");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = userService.getOne(queryWrapper);

        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setName("用户" + phone.substring(phone.length() - 4));
            user.setStatus(1);
            userService.save(user);
            log.info("新用户自动注册：{}", user);
        }

        // 验证码用过即焚，避免重复使用
        session.removeAttribute(phone);

        session.setAttribute("user", user.getId());
        return R.success(user);
    }

    /**
     * 练习 3：用户端退出登录
     * <p>
     * Session 方案下，服务端能做的很彻底：直接销毁会话，旧凭证立刻失效。
     * 如果换成 JWT（无状态），服务端默认「什么都做不了」——
     * 令牌在过期前依然有效，想让旧令牌立刻失效必须引入外部状态：
     * 黑名单（Redis 存 token 直到过期）、token_version 字段、或短有效期 + 刷新令牌。
     */
    @PostMapping("/logout")
    public R<String> logout(HttpSession session) {
        session.removeAttribute("user");
        session.invalidate();
        return R.success("退出成功");
    }
}
