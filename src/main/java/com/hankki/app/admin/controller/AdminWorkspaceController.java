package com.hankki.app.admin.controller;
import com.hankki.app.admin.service.AdminDashboardService;
import javax.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.hankki.app.admin.model.AdminDashboardView;
@Controller
public class AdminWorkspaceController {
    private final AdminDashboardService service;
    public AdminWorkspaceController(AdminDashboardService service) { this.service = service; }
    @GetMapping("/admin/dashboard")
    public String dashboard(@RequestParam(defaultValue="MONTH") String businessPeriod,HttpServletRequest request, Model model) {
        AdminDashboardView view=service.dashboard(AdminServiceNoticeController.actor(request),businessPeriod);
        model.addAttribute("stats",view.getStats());model.addAttribute("signups",view.getSignups());
        model.addAttribute("metrics",view.getMetrics());model.addAttribute("businessRows",view.getBusinessRows());
        model.addAttribute("reportHeatmap",view.getReportHeatmap());model.addAttribute("reportTotal",view.getReportTotal());
        model.addAttribute("apiSources",view.getApiSources());model.addAttribute("staleParkings",view.getStaleParkings());model.addAttribute("businessPeriod",view.getBusinessPeriod());
        AdminServiceNoticeController.common(model, "서비스 관리자 홈"); model.addAttribute("activeMenu", "dashboard");
        return "admin/dashboard";
    }
}
