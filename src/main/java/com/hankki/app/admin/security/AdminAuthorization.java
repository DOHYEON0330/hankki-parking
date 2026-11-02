package com.hankki.app.admin.security;
import com.hankki.app.servicenotice.mapper.ServiceNoticeMapper;
import com.hankki.app.servicenotice.service.NoticeProblem;
/** Uses the actual team's tblAuth.role_id. No default or guessed role number. */
public class AdminAuthorization {
    private final ServiceNoticeMapper mapper;
    private final Long roleId;
    public AdminAuthorization(ServiceNoticeMapper mapper, String configuredRoleId) {
        this.mapper = mapper;
        Long parsed = null;
        try { if (configuredRoleId != null && configuredRoleId.matches("[1-9][0-9]{0,18}")) parsed=Long.valueOf(configuredRoleId); }
        catch (NumberFormatException ignored) { /* Invalid configuration fails closed. */ }
        this.roleId = parsed;
    }
    public void requireAdmin(long memberId) {
        if (roleId == null) throw new NoticeProblem(503,"서비스 관리자 역할 번호가 설정되지 않았습니다. 권한 담당자와 연동 후 이용해 주세요.");
        if (memberId <= 0 || mapper.countAuthorizedAdmin(memberId,roleId) != 1)
            throw new NoticeProblem(403,"현재 서비스 관리자 권한으로 이용할 수 없습니다.");
    }
}
