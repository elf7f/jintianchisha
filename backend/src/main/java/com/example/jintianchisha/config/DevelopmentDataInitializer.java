package com.example.jintianchisha.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.jintianchisha.entity.PromptTemplate;
import com.example.jintianchisha.entity.SysUser;
import com.example.jintianchisha.mapper.PromptTemplateMapper;
import com.example.jintianchisha.mapper.SysUserMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
/**
 * 开发环境初始化器。
 *
 * <p>项目第一次启动时自动补齐演示账号和默认 Prompt 模板，
 * 避免每次都手动插入演示数据。</p>
 */
public class DevelopmentDataInitializer implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final PromptTemplateMapper promptTemplateMapper;
    private final PasswordEncoder passwordEncoder;

    public DevelopmentDataInitializer(SysUserMapper sysUserMapper,
                                      PromptTemplateMapper promptTemplateMapper,
                                      PasswordEncoder passwordEncoder) {
        this.sysUserMapper = sysUserMapper;
        this.promptTemplateMapper = promptTemplateMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        initUser("test01", "123456", "试吃用户");
        initPromptTemplates();
    }

    /**
     * 只在用户不存在时插入，避免每次重启都重复生成数据。
     */
    private void initUser(String username, String password, String nickname) {
        Long count = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (count != null && count > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(nickname);
        user.setStatus(1);
        user.setCreateTime(now);
        user.setUpdateTime(now);
        sysUserMapper.insert(user);
    }

    /**
     * 初始化系统内置模板。后续如果库里已经有相同类型和名称的模板，则不覆盖。
     */
    private void initPromptTemplates() {
        List<PromptTemplateSeed> seeds = List.of(
                new PromptTemplateSeed("通用推荐模板", "GENERAL", "优先给出日常、好执行、预算可控的建议。"),
                new PromptTemplateSeed("多人聚餐模板", "GROUP", "兼顾多人接受度，尽量做到荤素搭配和预算均衡。"),
                new PromptTemplateSeed("减脂轻食模板", "SLIM", "优先考虑高蛋白、低油盐、饱腹感和可持续执行。"),
                new PromptTemplateSeed("家常做饭模板", "HOME", "优先利用现有食材，步骤尽量控制在 20 分钟内。")
        );
        for (PromptTemplateSeed seed : seeds) {
            Long count = promptTemplateMapper.selectCount(new LambdaQueryWrapper<PromptTemplate>()
                    .eq(PromptTemplate::getTemplateType, seed.templateType())
                    .eq(PromptTemplate::getTemplateName, seed.templateName()));
            if (count != null && count > 0) {
                continue;
            }
            LocalDateTime now = LocalDateTime.now();
            PromptTemplate template = new PromptTemplate();
            template.setTemplateName(seed.templateName());
            template.setTemplateType(seed.templateType());
            template.setTemplateContent(seed.templateContent());
            template.setStatus(1);
            template.setCreateTime(now);
            template.setUpdateTime(now);
            promptTemplateMapper.insert(template);
        }
    }

    /**
     * 只在初始化阶段使用的模板种子定义。
     */
    private record PromptTemplateSeed(String templateName, String templateType, String templateContent) {
    }
}
