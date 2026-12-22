package ra.project_ojt_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.request.UserChangePasswordRequest;
import ra.project_ojt_backend.model.dto.request.UserInformationUpdateRequest;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.UserInformationResponse;
import ra.project_ojt_backend.security.UserDetailCustom;
import ra.project_ojt_backend.service.UserAccountService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/user/account")
@RequiredArgsConstructor
public class UserAccountController {
    private final UserAccountService userAccountService;

    // Thông tin tài khoản người dùng
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInformationResponse> getUserInformation(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom
    ) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<UserInformationResponse>builder()
                .status(200)
                .message("Lấy thông tin người dùng thành công")
                .data(userAccountService.getUserInformation(userId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Cập nhật thông tin người dùng
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserInformationResponse> updateUserInformation(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom,
            @Valid @RequestBody UserInformationUpdateRequest userUpdateRequest
    ) {
        Long userId = userDetailCustom.getUser().getUserId();
        return ApiResponse.<UserInformationResponse>builder()
                .status(200)
                .message("Cập nhật thông tin tài khoản thành công")
                .data(userAccountService.updateUserInformation(userId, userUpdateRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // Thay đổi mật khẩu (payload : oldPass, newPass, confirmNewPass)
    @PutMapping("/change-password")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> userChangePassword(
            @AuthenticationPrincipal UserDetailCustom userDetailCustom,
            @Valid @RequestBody UserChangePasswordRequest userPassword
    ) {
        Long userId = userDetailCustom.getUser().getUserId();
        userAccountService.userChangePassword(userId, userPassword.getOldPassword(), userPassword.getNewPassword());
        return ApiResponse.<Void>builder()
                .status(200)
                .message("Thay đổi mật khẩu thành công")
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
