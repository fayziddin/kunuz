package dasturlash.uz.util;

import dasturlash.uz.config.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {

//    public static ProfileEntity getCurrentEntity() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
//        // System.out.println(user.getUsername());
//        //Collection<GrantedAuthority> roles = (Collection<GrantedAuthority>) user.getAuthorities();
//        // Collection<? extends GrantedAuthority> authorities = user.getAuthorities();
//        return user.getProfile();
//    }

    public static Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return user.getId();
    }
}
