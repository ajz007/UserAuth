package com.scaler.capstone.userauth.auth;

import com.scaler.capstone.userauth.exceptions.UserAlreadyExistException;
import com.scaler.capstone.userauth.model.User;
import com.scaler.capstone.userauth.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService implements IAuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    @Override
    public User signup(String email, String password) {
        Optional<User> userOptional = userRepo.findUserByEmailId(email);
        if (userOptional.isPresent()) {
            throw new UserAlreadyExistException("User already exists for email: " + email);
        }

        User user = new User();
        user.setEmailId(email);
        user.setPassword(bCryptPasswordEncoder.encode(password));

        return userRepo.save(user);
    }

    @Override
    public Pair<User, String> login(String email, String password) {
        throw new UnsupportedOperationException("Login is not implemented in Phase 0");
    }

    @Override
    public Boolean validateToken(String token, Long userId) {
        throw new UnsupportedOperationException("Token validation is not implemented in Phase 0");
    }
}
