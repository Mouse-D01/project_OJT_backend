package ra.project_ojt_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.request.UserRegisterRequest;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.UserRegisterResponse;
import ra.project_ojt_backend.service.UserService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    // đăng ký tài khoản user
    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserRegisterResponse> UserSignUp(@Valid @RequestBody UserRegisterRequest userSignUpRequest) {
        return ApiResponse.<UserRegisterResponse>builder()
                .status(201)
                .message("Đăng ký tài khoản thành công")
                .data(userService.userSignUp(userSignUpRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
