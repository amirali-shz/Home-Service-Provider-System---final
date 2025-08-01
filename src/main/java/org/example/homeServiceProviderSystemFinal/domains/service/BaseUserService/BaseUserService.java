package org.example.homeServiceProviderSystemFinal.domains.service.BaseUserService;


import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;

import java.util.function.Consumer;

public interface BaseUserService<T extends Person, DTO> {

    void register(DTO dto);

    <T> void updateFieldIfPresent(T newValue, Consumer<T> setter);

}
