package ra.project_ojt_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.request.UserRegisterRequest;
import ra.project_ojt_backend.model.dto.request.UserSignInRequest;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.UserRegisterResponse;
import ra.project_ojt_backend.model.dto.response.UserSignInResponse;
import ra.project_ojt_backend.service.AuthService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService userService;

    // đăng ký tài khoản user
    @PostMapping("/sign-up")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserRegisterResponse> userRegister(@Valid @RequestBody UserRegisterRequest userRegisterRequest) {
        return ApiResponse.<UserRegisterResponse>builder()
                .status(201)
                .message("Đăng ký tài khoản thành công")
                .data(userService.userRegister(userRegisterRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }

    // đăng nhập
    @PostMapping("/sign-in")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserSignInResponse>  userSignIn(@Valid @RequestBody UserSignInRequest userSignInRequest) {
        return ApiResponse.<UserSignInResponse>builder()
                .status(200)
                .message("Đăng nhập thành công")
                .data(userService.userSignIn(userSignInRequest))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
