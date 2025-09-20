package com.example.gestorTareas.modelo;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

@Entity //Anotacion de spring JPA define una clase java como Tabla
@Table (name = "usuario") //Anotacion de JPA; Mapea la entidad a la tabla "usuario"
@Getter
@Setter
@NoArgsConstructor  //Genera un constructor sin argumentos.
@AllArgsConstructor // Genera un constructor con un argumento para cada campo de la clase.
@Builder
public class Usuario {

    @Id //Anotacion JPA para indicar clave primaria
	@GeneratedValue(strategy = GenerationType.IDENTITY) //Anotacion JPA, indicar como va funcionar nuestra clave primaria
	private long id;

	@Column(unique = true, nullable = false) //Esta anotación mapea un atributo de la entidad a una columna específica en la tabla
	private String username;

	@Column(nullable = false)
	private String password;

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Set<Rol> getRoles() {
        return roles;
    }

    public Set<Tarea> getTareas() {
        return tareas;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRoles(Set<Rol> roles) {
        this.roles = roles;
    }

    public void setTareas(Set<Tarea> tareas) {
        this.tareas = tareas;
    }

    /*
	@ManyToMany: Indica que un Usuario puede tener muchos Roles y un Rol puede estar asociado con muchos Usuario
	fetch = FetchType.EAGER: Le dice a Hibernate que, cada vez que cargue un objeto User de la base de datos, también debe cargar inmediatamente
	todos los Role asociados.
	@JoinTable: En las relaciones de muchos-a-muchos, se necesita una tabla intermedia (o "tabla de unión") para mapear las conexiones entre las dos entidades.
	Esta anotación especifica cómo se debe crear y configurar esa tabla.
	name = "user_roles": Define el nombre de la tabla de unión en la base de datos, que en este caso se llamará user_roles.
	joinColumns = @JoinColumn(name = "usuario_id"): Le dice a la tabla de unión que la columna que hace referencia a la entidad actual (Usuario) se llamará usuario_id.
	Esta columna será una clave foránea que apunta a la clave primaria de la tabla users.
	inverseJoinColumns = @JoinColumn(name = "role_id"): Le dice a la tabla de unión que la columna que hace referencia a la "entidad inversa" (Role) se llamará role_id.
	Esta columna será una clave foránea que apunta a la clave primaria de la tabla roles.
	*/

	//Uniendo las tabla usuario_rol con una relacion de muchos a muchos
	@ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "usuario_id"),
        inverseJoinColumns = @JoinColumn(name = "rol_id")
    )

    private Set<Rol> roles = new HashSet<>();

	/*
	 @JoinTable: Se usa para relaciones de muchos-a-muchos y crea una tabla física separada para vincular las dos entidades.

	 @JoinColumn: Se usa para relaciones de muchos-a-uno (o uno-a-uno) y crea una columna de clave foránea directamente en la tabla de la entidad.

	/*
	 mappedBy = "usuario": Esta es la parte más importante.
	 Le dice a Hibernate que esta relación es "bidireccional" y que la entidad Tarea es la
	 dueña de la relación. La entidad Tarea tiene un campo llamado assignedUser
	 que gestiona la clave foránea (usuario_id).

	 Por lo tanto, no es necesario especificar la columna de unión aquí,
	 ya que el mapeo lo hace la otra entidad.

	 cascade = CascadeType.ALL:	Esto define una "operación en cascada".
	 Si realizas una operación de persistencia (como persist, merge, remove)
	 en un objeto Usuario, esta operación se "cascadeará" a todas sus entidades Tarea asociadas.
	 Por ejemplo, si eliminas un User, todas sus Task asociadas también serán eliminadas.

		orphanRemoval = true: Esta configuración es una mejora de
		cascade = CascadeType.REMOVE. Si eliminas una Task de la colección tasks
		de un Usuario (por ejemplo, user.getTasks().remove(task)),
		Hibernate automáticamente detectará que la Task ha quedado
		"huérfana" y la eliminará de la base de datos.
		Es una excelente práctica para asegurar que no queden registros flotantes.
	 */

	//Relacion de uno a muchos con nuestra tabla tareas
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)

    private Set<Tarea> tareas = new HashSet<>();

}

/* Anotacion para @Column
name: El nombre de la columna en la base de datos. Por defecto, es el mismo nombre que el atributo de la clase.
nullable: Indica si la columna puede ser nula. Por defecto, es true.
unique: Indica si la columna debe tener valores únicos. Por defecto, es false.
length: Define la longitud máxima de la columna, especialmente útil para atributos de tipo String.
precision y scale: Se usan para atributos numéricos como BigDecimal y BigInteger */

/*
 @GeneratedValue:
Esta anotación se utiliza en conjunto con @Id para definir la estrategia de generación de la clave primaria. Algunas estrategias comunes son:
GenerationType.AUTO: Spring Boot determina la estrategia de generación más adecuada para la base de datos utilizada.
GenerationType.IDENTITY: Utiliza una columna de identidad en la base de datos (por ejemplo, AUTO_INCREMENT en MySQL).
GenerationType.SEQUENCE: Utiliza una secuencia de base de datos para generar valores únicos.
GenerationType.TABLE: Utiliza una tabla separada para almacenar los valores de la secuencia.
 */
