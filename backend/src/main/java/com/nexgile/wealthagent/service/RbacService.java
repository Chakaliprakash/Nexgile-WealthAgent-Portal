package com.nexgile.wealthagent.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class RbacService {

    private static final Set<String> ADMIN_ROLES = Set.of(
            "Compliance / Operations Admin",
            "SYSTEM_ADMIN",
            "OPERATIONS"
    );

    private static final Set<String> APPROVAL_ROLES = Set.of(
            "Financial / Senior Advisor",
            "Retirement Plan Sponsor / Trustee",
            "Compliance / Operations Admin",
            "Individual Client / Household Owner",
            "ADVISOR"
    );

    public void requireAdmin(String roleHeader) {
        if (roleHeader == null || roleHeader.isBlank()) return; // allow default internal calls
        if (!ADMIN_ROLES.contains(roleHeader)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Role '" + roleHeader + "' is not authorized for Enterprise Admin operations.");
        }
    }

    public void requireApprovalAuthority(String roleHeader) {
        if (roleHeader == null || roleHeader.isBlank()) return;
        if (!APPROVAL_ROLES.contains(roleHeader)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Role '" + roleHeader + "' has read-only access and cannot approve transactions.");
        }
    }
}
