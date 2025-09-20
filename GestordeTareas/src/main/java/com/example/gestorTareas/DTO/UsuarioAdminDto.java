package com.example.gestorTareas.DTO;

import java.util.Set;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class UsuarioAdminDto {

	private Long id;
	private String username;
	private String password;
	private Set<String> roles;
	private long pendingTasks;

    public UsuarioAdminDto(Long id, String username, String password, Set<String> roles, long pendingTasks) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.roles = roles;
        this.pendingTasks = pendingTasks;
    }
    public UsuarioAdminDto(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(long pendingTasks) {
        this.pendingTasks = pendingTasks;
    }
}



