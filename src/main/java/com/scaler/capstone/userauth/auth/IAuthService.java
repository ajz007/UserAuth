package com.scaler.capstone.userauth.auth;

import com.scaler.capstone.userauth.model.User;
import org.springframework.data.util.Pair;

public interface IAuthService {
    User signup(String email, String password);

    Pair<User,String> login(String email, String password);

    Boolean validateToken(String token,Long userId);
}
