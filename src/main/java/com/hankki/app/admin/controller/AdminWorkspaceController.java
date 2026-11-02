package com.hankki.app.admin.controller;
import com.hankki.app.admin.service.AdminDashboardService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class AdminWorkspaceController {
    private final AdminDashboardService service;
    public AdminWorkspaceController(AdminDashboardService service) { this.service = service; }
    @GetMapping("/admin/dashboard")
    public String dashboard(HttpServletRequest request, Model model) {
        model.addAttribute("stats", service.summary(AdminServiceNoticeController.actor(request)));
        model.addAttribute("signups", service.recentSignups(AdminServiceNoticeController.actor(request)));
        AdminServiceNoticeController.common(model, "서비스 관리자 홈"); model.addAttribute("activeMenu", "dashboard");
        return "admin/dashboard";
    }
}
