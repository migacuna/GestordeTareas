package com.example.gestorTareas.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="rol")
@Builder
public class Rol {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	//@Enumerated(EnumType.ORDINAL) //Sirve para mapear el tipo de Enum del dato a guardar de tipo Entero
	@Enumerated(EnumType.STRING) //Sirve para mapear el tipo de Enum del dato a guardar de tipo String, exite
	@Column(length = 20, unique = true, nullable = false)
	private ERole name; // Enum para los nombres de los roles

    public long getId() {
        return id;
    }

    public ERole getName() {
        return name;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setName(ERole name) {
        this.name = name;
    }
}
