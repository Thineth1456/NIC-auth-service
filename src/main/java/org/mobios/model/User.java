package org.mobios.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@Data
@NoArgsConstructor
public class User {
    private String UserId;
    private String userName;
    private String userEmail;
    private String passwordCOde;
}
