package com.campus.eventmanager.iam.application.service.contract;

import com.campus.eventmanager.iam.application.commands.LoginUserCommand;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import com.campus.eventmanager.iam.application.dto.LoginResponse;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {

    void registerTeacher (
            RegisterTeacherCommand command
    );

    void registerStudent (
            RegisterStudentCommand command
    );

    LoginResponse login (
            LoginUserCommand command
    );

}
