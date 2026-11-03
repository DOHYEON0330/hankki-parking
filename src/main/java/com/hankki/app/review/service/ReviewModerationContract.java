package com.hankki.app.review.service;

import com.hankki.app.common.OracleVarchar;
import java.util.*;
import org.springframework.core.env.Environment;

/** No default public-consumer agreement or persisted request codes are inferred from an empty DB. */
public final class ReviewModerationContract {
    private final String publicReadMode, approved, rejected;
    private final Set<String> requestTypes;
    public ReviewModerationContract(Environment env) {
        publicReadMode=env.getProperty("ADMIN_REVIEW_PUBLIC_READ_MODE");
        approved=env.getProperty("ADMIN_REVIEW_REQUEST_APPROVED_STATUS");
        rejected=env.getProperty("ADMIN_REVIEW_REQUEST_REJECTED_STATUS");
        String types=env.getProperty("ADMIN_REVIEW_REQUEST_TYPES");
        Set<String> parsed=new LinkedHashSet<>();
        if(types!=null) for(String type:types.split(",",-1)) {
            if(!code(type) || !parsed.add(type)) {parsed.clear();break;}
        }
        requestTypes=Collections.unmodifiableSet(parsed);
    }
    public boolean isVisibilityConfigured() {return "VISIBLE_ONLY_DYNAMIC".equals(publicReadMode);}
    public boolean isRequestConfigured() {
        return isVisibilityConfigured() && code(approved) && code(rejected)
            && !approved.equals(rejected) && !"PENDING".equals(approved) && !"PENDING".equals(rejected) && !requestTypes.isEmpty();
    }
    private static boolean code(String value) {
        return value!=null && !value.isBlank() && value.equals(value.strip()) && OracleVarchar.fitsUtf8Bytes(value,20);
    }
    public boolean accepts(String type) {return requestTypes.contains(type);}
    public String status(boolean approve) {return approve?approved:rejected;}
}
