package com.campus.eventmanager.catalog.user.application.service.contract;

import com.campus.eventmanager.catalog.user.application.commands.ActivateUserAccountCommand;
import com.campus.eventmanager.catalog.user.application.commands.PromoteStudentCommand;
import com.campus.eventmanager.catalog.user.application.dto.UserResponse;
import com.campus.eventmanager.iam.application.commands.RegisterStudentCommand;
import com.campus.eventmanager.iam.application.commands.RegisterTeacherCommand;
import org.springframework.stereotype.Service;

@Service
public interface UserCommandService {

    void registerStudent(
            RegisterStudentCommand command
    );

    void registerTeacher(
            RegisterTeacherCommand command
    );

    UserResponse activateUserAccount (
            ActivateUserAccountCommand command
    );

    void promoteStudent (
            PromoteStudentCommand command
    );
}
