package com.campus.eventmanager.iam.presentation.mapper;

import com.campus.eventmanager.iam.application.commands.LoginUserCommand;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import com.campus.eventmanager.iam.presentation.dto.LoginUserRequest;
import com.campus.eventmanager.iam.presentation.dto.RegisterStudentRequest;
import com.campus.eventmanager.iam.presentation.dto.RegisterTeacherRequest;
import org.mapstruct.Mapper;
import com.campus.eventmanager.catalog.user.domain.enums.Role;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", imports = {Role.class})
public interface AuthRestMapper {

    @Mapping(target = "role", expression = "java(Role.TEACHER)")
    RegisterTeacherCommand toCommand(RegisterTeacherRequest dto);

    @Mapping(target = "role", expression = "java(Role.STUDENT)") // Force role to Student
    RegisterStudentCommand toCommand(RegisterStudentRequest dto);

    LoginUserCommand toCommand (LoginUserRequest request);

}
