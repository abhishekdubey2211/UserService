package com.jodo.user.service;
import com.jodo.user.model.dto.EndUserDTO;

import java.util.List;

public interface EndUserService {

    EndUserDTO createUser(EndUserDTO dto);

    EndUserDTO getUserById(String userId);

    EndUserDTO getUserByUsername(String username);

    List<EndUserDTO> getAllUsers();

    EndUserDTO updateUser(String userId, EndUserDTO dto);

    void blockUser(String userId);

    void deleteUser(String userId);
}
