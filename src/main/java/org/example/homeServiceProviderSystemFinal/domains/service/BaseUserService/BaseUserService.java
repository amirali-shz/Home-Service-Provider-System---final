package org.example.homeServiceProviderSystemFinal.domains.service.BaseUserService;


import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;

import java.util.function.Consumer;

public interface BaseUserService<T extends Person, DTO> {

    void register(DTO dto);

//    T login (String username, String password);

    <T> void updateFieldIfPresent(T newValue, Consumer<T> setter);

}
