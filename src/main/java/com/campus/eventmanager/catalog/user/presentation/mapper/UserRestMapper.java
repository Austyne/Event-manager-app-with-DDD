package com.campus.eventmanager.catalog.user.presentation.mapper;

import com.campus.eventmanager.catalog.user.application.commands.ActivateUserAccountCommand;
import com.campus.eventmanager.catalog.user.application.commands.PromoteStudentCommand;
import com.campus.eventmanager.catalog.user.presentation.dto.ActivateUserAccountRequest;
import com.campus.eventmanager.catalog.user.presentation.dto.PromoteStudentRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserRestMapper {

    PromoteStudentCommand toCommand (PromoteStudentRequest request);

    ActivateUserAccountCommand toCommand (ActivateUserAccountRequest request);

}
