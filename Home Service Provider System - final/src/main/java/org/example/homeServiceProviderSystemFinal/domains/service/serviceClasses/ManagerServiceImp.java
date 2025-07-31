package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Manager;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.*;
import org.example.homeServiceProviderSystemFinal.dto.*;
import org.example.homeServiceProviderSystemFinal.myExceptions.RepetitionException;
import org.example.homeServiceProviderSystemFinal.repository.ManagerRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ManagerServiceImp implements ManagerService {

    private final ManagerRepository repository;
    private final ValidatorUtil validatorUtil;
    private final Mapper mapper;

    @Override
    public void register(ManagerCreationDTO dto) {
        validatorUtil.validate(dto);

        if (repository.findByEmail(dto.email()).isPresent()) {
            throw new RepetitionException("Email already exists");
        }
        Manager manager = mapper.createManagerDtoToEntity(dto);
        manager.setEnabled(true);
        repository.save(manager);
    }

}
