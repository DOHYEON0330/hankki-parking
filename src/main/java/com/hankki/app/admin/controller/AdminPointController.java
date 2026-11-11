package com.hankki.app.admin.controller;

import com.hankki.app.common.model.AdminPage;
import com.hankki.app.point.model.*;
import com.hankki.app.point.service.PointService;
import com.hankki.app.servicenotice.service.NoticeProblem;
import java.util.List;
import javax.servlet.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/points")
public class AdminPointController {
    private final PointService service;
    public AdminPointController(PointService service) { this.service=service; }
    @InitBinder("query") public void bindQuery(WebDataBinder binder) {
        binder.setAllowedFields("q","status","page","tab","balance","sourceType","from","to");
    }
    @InitBinder("policyForm") public void bindForm(WebDataBinder binder) { binder.setAllowedFields("pointAmount","limitAmount","usableFlag","revision"); }
    @GetMapping("/settings")
    public String settings(@RequestParam(required=false) Long policyId,HttpServletRequest request,Model model) {
        policyModel(AdminServiceNoticeController.actor(request),policyId,model,true);return "admin/point/settings";
    }
    @PostMapping("/settings/{id:[0-9]+}")
    public String update(@PathVariable long id,@ModelAttribute("policyForm") PointPolicyForm form,HttpServletRequest request,
                         HttpServletResponse response,Model model,RedirectAttributes redirect) {
        long actor=AdminServiceNoticeController.actor(request);service.authorize(actor);
        if(!form.validate().isEmpty()) {
            policyModel(actor,id,model,false);model.addAttribute("errors",form.validate());response.setStatus(400);return "admin/point/settings";
        }
        service.updatePolicy(actor,id,form);redirect.addFlashAttribute("successMessage","포인트 정책을 저장했습니다. 이후 지급부터 적용됩니다.");
        return "redirect:/admin/points/settings?policyId="+id;
    }
    private void policyModel(long actor,Long selectedId,Model model,boolean initializeForm) {
        List<PointPolicy> policies=service.policies(actor);
        PointPolicy selected=null;
        if(selectedId!=null) selected=policies.stream().filter(p->p.getPolicyId().equals(selectedId)).findFirst().orElseThrow(()->new NoticeProblem(404,"정책을 찾을 수 없습니다."));
        else if(!policies.isEmpty())selected=policies.get(0);
        common(model,"포인트 설정","point-settings");model.addAttribute("policies",policies);model.addAttribute("selectedPolicy",selected);
        if(initializeForm) model.addAttribute("policyForm",selected==null ? new PointPolicyForm() : PointPolicyForm.from(selected));
    }
    @GetMapping({"","/"})
    public String list(@ModelAttribute("query") PointQuery query,HttpServletRequest request,Model model) {
        long actor=AdminServiceNoticeController.actor(request);
        // No query-supplied member ID: a member-specific scope is set only by the path handler.
        query.setMemberId(null);
        AdminPage<?> page="members".equals(query.getTab()) ? service.members(actor,query) : service.transactions(actor,query);
        common(model,"포인트 관리","points");AdminContentController.page(model,query,page);
        model.addAttribute("rows",page.getRows());model.addAttribute("summary",service.summary(actor));
        model.addAttribute("sourceTypes",service.sourceTypes(actor));cancellationModel(model);return "admin/point/list";
    }
    @GetMapping("/members/{id:[0-9]+}")
    public String member(@PathVariable long id,@ModelAttribute("query") PointQuery query,HttpServletRequest request,Model model) {
        long actor=AdminServiceNoticeController.actor(request);query.setTab("transactions");query.setMemberId(id);
        PointMember member=service.member(actor,id);AdminPage<PointTransaction> page=service.transactions(actor,query);
        common(model,"회원 포인트 내역","points");AdminContentController.page(model,query,page);
        model.addAttribute("member",member);model.addAttribute("rows",page.getRows());model.addAttribute("sourceTypes",service.sourceTypes(actor));
        cancellationModel(model);return "admin/point/member";
    }
    private void cancellationModel(Model model) {
        model.addAttribute("cancellationConfigured",service.isCancellationConfigured());model.addAttribute("rewardTransactionType",service.getRewardTransactionType());
    }
    @PostMapping("/transactions/{id:[0-9]+}/cancel")
    public String cancel(@PathVariable long id,@RequestParam String reason,@RequestParam String revision,@RequestParam(required=false) Long memberId,HttpServletRequest request,RedirectAttributes redirect) {
        service.cancel(AdminServiceNoticeController.actor(request),id,reason,revision);
        redirect.addFlashAttribute("successMessage","지급 취소 내역을 확인했습니다. 원지급과 취소 기록은 보존됩니다.");
        return memberId==null ? "redirect:/admin/points" : "redirect:/admin/points/members/"+memberId;
    }
    @PostMapping("/adjustments")
    public void adjustment(HttpServletRequest request) { service.rejectManualAdjustment(AdminServiceNoticeController.actor(request)); }
    private static void common(Model model,String title,String active) {
        AdminServiceNoticeController.common(model,title);model.addAttribute("activeMenu",active);
    }
}
