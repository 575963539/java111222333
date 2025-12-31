//package com.example.demo;
//
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import java.time.Duration;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//@Controller
//public class IndexController {
//
//    @GetMapping("/index")
//    public String showIndex() {
//        return "index";
//    }
//
//    @GetMapping("/check")
//    public String checkDeadline(@RequestParam("time") String timeStr, Model model) {
//        try {
//            // 1. 兼容处理：HTML5 传过来的格式通常是 2023-10-27T14:30
//            // 这种格式 LocalDateTime.parse 直接支持，但我们加个保险
//            LocalDateTime deadline = LocalDateTime.parse(timeStr);
//            LocalDateTime now = LocalDateTime.now();
//
//            Duration d = Duration.between(now, deadline);
//            long totalSeconds = d.getSeconds();
//
//            // 2. 防御编程：如果死线已过，全部设为 0
//            if (totalSeconds < 0) {
//                totalSeconds = 0;
//            }
//
//            // 3. 计算各个单位
//            long days = totalSeconds / 86400;
//            long hours = (totalSeconds % 86400) / 3600;
//            long minutes = (totalSeconds % 3600) / 60;
//            long seconds = totalSeconds % 60;
//
//            // 4. 将数据塞给 Thymeleaf 页面
//            model.addAttribute("days", days);
//            model.addAttribute("hours", hours);
//            model.addAttribute("minutes", minutes);
//            model.addAttribute("seconds", seconds);
//            model.addAttribute("targetTime", timeStr.replace("T", " ")); // 顺便传回一个好看的时间显示
//
//            return "deadline";
//
//        } catch (Exception e) {
//            // 如果解析失败，打印个日志，回首页
//            System.out.println("时间解析失败: " + timeStr);
//            return "redirect:/index";
//        }
//    }
//}

package com.example.demo;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class IndexController {

    @GetMapping("/index")
    public String showIndex() {
        return "index";
    }

    // 这里就是刚才报错的原因：名字没对上！现在改成 /calculate
    @GetMapping("/calculate")
    public String calculateDeadline(@RequestParam("startTime") String startTime,
                                    @RequestParam("hoursToAdd") int hoursToAdd,
                                    Model model) {
        try {
            // 1. 解析输入的起始时间
            LocalDateTime start = LocalDateTime.parse(startTime);

            // 2. 核心逻辑：增加小时数
            LocalDateTime deadline = start.plusHours(hoursToAdd);

            // 3. 格式化输出
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String result = deadline.format(formatter);

            // 4. 将数据塞给 result.html
            model.addAttribute("start", startTime.replace("T", " "));
            model.addAttribute("added", hoursToAdd);
            model.addAttribute("result", result);

            return "result"; // 确保你 templates 文件夹下有 result.html
//11
        } catch (Exception e) {
            System.out.println("计算出错: " + e.getMessage());
            return "redirect:/index";
        }
    }
}