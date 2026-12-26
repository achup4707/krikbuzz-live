
package com.krikbuzz.backend.controller;

import com.krikbuzz.backend.dto.BadgeResponse;
import com.krikbuzz.backend.dto.UserBadgeSummary;

import com.krikbuzz.backend.service.BadgeService;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/badges")
public class BadgeController {

    private final BadgeService badgeService;

    public BadgeController(
            BadgeService badgeService
    ) {

        this.badgeService = badgeService;
    }

    // ==========================================
    // GET ALL AVAILABLE BADGES
    // ==========================================

    @GetMapping
    public ResponseEntity<List<BadgeResponse>>
    getAllBadges() {

        return ResponseEntity.ok(
                badgeService.getAllBadges()
        );
    }

    // ==========================================
    // GET LOGGED-IN USER'S BADGE SUMMARY
    // ==========================================

    @GetMapping("/me")
    public ResponseEntity<UserBadgeSummary>
    getMyBadges(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.parseLong(
                jwt.getSubject()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        badgeService
                                .getUserBadgeSummary(userId)
                );
    }

    // ==========================================
    // GET UNLOCKED BADGES
    // ==========================================

    @GetMapping("/me/unlocked")
    public ResponseEntity<List<BadgeResponse>>
    getMyUnlockedBadges(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.parseLong(
                jwt.getSubject()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        badgeService
                                .getUnlockedBadges(userId)
                );
    }

    // ==========================================
    // GET RECENT ACHIEVEMENTS
    // ==========================================

    @GetMapping("/me/recent")
    public ResponseEntity<List<BadgeResponse>>
    getMyRecentBadges(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.parseLong(
                jwt.getSubject()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(
                        badgeService
                                .getRecentBadges(userId)
                );
    }
}
