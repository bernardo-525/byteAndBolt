package com.byteandbolt.byteAndBolt.service;

import com.byteandbolt.byteAndBolt.DTOs.UserLoginDTO;
import com.byteandbolt.byteAndBolt.DTOs.UserRegisterDTO;
import com.byteandbolt.byteAndBolt.DTOs.UserResponseDTO;
import com.byteandbolt.byteAndBolt.entity.UserEntity;
import com.byteandbolt.byteAndBolt.exception.BabErrorMessage;
import com.byteandbolt.byteAndBolt.exception.BabException;
import com.byteandbolt.byteAndBolt.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO createUser(UserRegisterDTO userDTO) {
        List<UserEntity> existingUsers = userRepository.findByEmail(userDTO.getEmail());
        if(!existingUsers.isEmpty()){
            throw new BabException(BabErrorMessage.EMAIL_ALREADY_EXISTS);
        }
        UserEntity userEntity = new UserEntity();
        userEntity.setName(userDTO.getName());
        userEntity.setEmail(userDTO.getEmail());
        userEntity.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        UserEntity savedUser = userRepository.save(userEntity);
        UserResponseDTO responseDTO = new UserResponseDTO();
        responseDTO.setName(savedUser.getName());
        responseDTO.setEmail(savedUser.getEmail());
        responseDTO.setCreatedAt(savedUser.getCreatedAt());

        return responseDTO;
    }

    public String login (UserLoginDTO userDTO) {
        List<UserEntity> existingUsers = userRepository.findByEmail(userDTO.getEmail());
        if(existingUsers.isEmpty()){
            throw new BabException(BabErrorMessage.INVALID_CREDENTIALS);
        }
        UserEntity userEntity = existingUsers.get(0);
        if(!passwordEncoder.matches(userDTO.getPassword(), userEntity.getPassword())){
            throw new BabException(BabErrorMessage.INVALID_CREDENTIALS);
        }
        return "Login successful";
    }


}
