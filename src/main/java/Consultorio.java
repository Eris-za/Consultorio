import java.util.Scanner;
public class Consultorio{
    //  PERSONA 1
    static Scanner input = new Scanner(System.in);

    static String[][] nombres = new String[5][7];      // nombre de cada paciente
    static int[][] edades = new int[5][7];             // edad de cada paciente
    static int[][] expedientes = new int[5][7];        // numero de expediente, si vale 0 hora libre
    static String[][] telefonos = new String[5][7];    // telefono de cada paciente
    static String[][] motivos = new String[5][7];      // motivo de cada cita
    static boolean[][] atendidas = new boolean[5][7];  // true = ya se atendio y cobro, false = sigue pendiente

    static final String[] NOMBRES_DIAS = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes"};
    static final String USUARIO_CORRECTO = "recepcion";
    static final String CLAVE_CORRECTA = "1234";

    // aqui el metodo buscarPorExpediente guarda el usuario encontrado
    static int filaEncontrada = 0;
    static int columnaEncontrada = 0;

    // aqui el metodo pedirDiaYHora guarda la fila y columna de la cita
    static int filaCita = 0;
    static int columnaCita = 0;

    // contadores para el final
    static int citasAgendadas = 0;
    static int citasAtendidas = 0;
    static int citasCanceladas = 0;
    static double dineroCobrado = 0;
    static double descuentoTotal = 0;

    static boolean login() {
        int intentos = 0;

        while (intentos < 3) {
            System.out.println("Usuario:");
            String usuario = input.nextLine();
            System.out.println("Contraseña:");
            String clave = input.nextLine();

            if (usuario.equalsIgnoreCase(USUARIO_CORRECTO) && clave.equals(CLAVE_CORRECTA)) {
                System.out.println("Bienvenida al sistema.");
                return true;
            }
            // si llego aqui, se equivoco: sumamos un intento fallido
            intentos++;
            System.out.println("Datos incorrectos. Intento " + intentos + " de 3.");
        }
        System.out.println("Sistema bloqueado.");
        return false;
    }

    static void menu() {
        int opcion;

        do {
            System.out.println();
            System.out.println("=== CONSULTORIO SALUD FÁCIL ===");
            System.out.println("1. Agendar cita");
            System.out.println("2. Ver agenda");
            System.out.println("3. Buscar paciente por expediente");
            System.out.println("4. Actualizar edad y teléfono");
            System.out.println("5. Cancelar cita");
            System.out.println("6. Atender y cobrar");
            System.out.println("7. Salir");
            System.out.println("Elige una opción:");

            opcion = input.nextInt();
            input.nextLine(); // limpia el scanner despues de una seleccion

            switch (opcion) {
                case 1: agendarCita(); break;
                case 2: verAgenda(); break;
                case 3: buscarPaciente(); break;
                case 4: actualizarPaciente(); break;
                case 5: cancelarCita(); break;
                case 6: atenderYCobrar(); break;
                case 7: mostrarEstadisticas(); break;
                default: System.out.println("Opción no válida.");
            }

        } while (opcion != 7);
    }

    // busca un expediente en toda la agenda
    // regresa true si lo encontro y false si no existe.
    // Si lo encontro, guarda en filaEncontrada y columnaEncontrada donde esta.
    static boolean buscarPorExpediente(int expediente) {
        // ciclo de afuera: recorre las 5 filas (los dias)
        for (int i = 0; i < 5; i++) {
            // ciclo de adentro: recorre las 7 columnas (las horas) de ese dia
            for (int j = 0; j < 7; j++) {
                if (expedientes[i][j] == expediente) {
                    filaEncontrada = i;
                    columnaEncontrada = j;
                    return true;   // si esta
                }
            }
        }
        return false;   // reviso todo y no lo encontro
    }

    // revisa que el dia y la hora sean validos
    // Regresa true si estan bien y false si no (y avisa cual esta mal).
    static boolean diaYHoraSonValidos(int dia, int hora) {
        if (dia < 1 || dia > 5) {
            System.out.println("Día no válido. Solo de lunes (1) a viernes (5).");
            return false;
        }
        if (hora < 9 || hora > 15) {
            System.out.println("Hora no válida. El horario es de 9 a 15.");
            return false;
        }
        return true;
    }

    static boolean pedirDiaYHora() {
        System.out.println("Día de la cita (1=Lunes, 2=Martes, 3=Miércoles, 4=Jueves, 5=Viernes):");
        int dia = input.nextInt();
        System.out.println("Hora de la cita (de 9 a 15):");
        int hora = input.nextInt();
        input.nextLine();

        if (diaYHoraSonValidos(dia, hora) == false) {
            return false;
        }

        filaCita = dia - 1;
        columnaCita = hora - 9;
        return true;
    }

    // revisa que el expediente exista en la agenda
    // lo deja su posicion en filaEncontrada y columnaEncontrada si todo bien
    static boolean existePaciente(int expediente) {
        if (expediente <= 0 || buscarPorExpediente(expediente) == false) {
            System.out.println("No existe un paciente con ese expediente.");
            return false;
        }
        return true;
    }

    static void mostrarDatosCita(int fila, int columna) {
        System.out.println("Paciente: " + nombres[fila][columna]);
        System.out.println("Expediente: " + expedientes[fila][columna]);
        System.out.println("Motivo: " + motivos[fila][columna]);
    }

    //  PERSONA 2
    static void agendarCita() {
        System.out.println("--- AGENDAR CITA ---");

        //pedir el expediente
        System.out.println("Número de expediente:");
        int expediente = input.nextInt();
        input.nextLine();

        // el 0 esta reservado para marcar casillas libres, asi que no se permite
        if (expediente <= 0) {
            System.out.println("El expediente debe ser mayor a 0.");
            return;   // "return" sale del metodo sin agendar nada
        }

        String nombre;
        int edad;
        String telefono;

        //este paciente ya tiene otra cita en la agenda?
        if (buscarPorExpediente(expediente)) {
            // Si existe: usamos los datos que ya estaban guardados,
            // asi no se repite el paciente ni se vuelven a pedir sus datos
            nombre = nombres[filaEncontrada][columnaEncontrada];
            edad = edades[filaEncontrada][columnaEncontrada];
            telefono = telefonos[filaEncontrada][columnaEncontrada];
            System.out.println("Paciente ya registrado: " + nombre);
        } else {
            // no existe: es un paciente nuevo, pedimos sus datos
            System.out.println("Nombre:");
            nombre = input.nextLine();
            System.out.println("Edad:");
            edad = input.nextInt();
            input.nextLine();
            System.out.println("Teléfono:");
            telefono = input.nextLine();
        }

        // pedir el motivo, el dia y la hora de la cita
        System.out.println("Motivo de la cita:");
        String motivo = input.nextLine();

        // pedir dia y hora y revisar que esten dentro del horario
        if (pedirDiaYHora() == false) {
            return;
        }
        int fila = filaCita;
        int columna = columnaCita;

        //  ese horario ya esta ocupado?
        if (expedientes[fila][columna] != 0) {
            System.out.println("Ese horario ya está ocupado.");
            return;
        }

        // el paciente ya tiene otra cita ese mismo dia?
        for (int i = 0; i < 7; i++) {
            if (expedientes[fila][i] == expediente) {
                System.out.println("Este paciente ya tiene una cita ese día.");
                return;
            }
        }

        //si llego hasta aqui, todo esta bien. Guardamos la cita
        nombres[fila][columna] = nombre;
        edades[fila][columna] = edad;
        expedientes[fila][columna] = expediente;
        telefonos[fila][columna] = telefono;
        motivos[fila][columna] = motivo;
        atendidas[fila][columna] = false;   // todavia no se atiende

        citasAgendadas++;   // suma 1 al contador de estadisticas
        System.out.println("Cita agendada correctamente.");
    }

    //  PERSONA 3

    // muestra toda la semana
    static void verAgenda() {
        System.out.println("--- AGENDA DE LA SEMANA ---");

        for (int i = 0; i < 5; i++) {
            System.out.println();
            System.out.println(NOMBRES_DIAS[i] + ":");

            for (int j = 0; j < 7; j++) {
                int hora = 9 + j;

                if (expedientes[i][j] == 0) {
                    // expediente 0 = nadie ocupa esta hora
                    System.out.println("  " + hora + ":00 - Libre");
                } else {
                    // hay una cita: vemos si ya se atendio o sigue pendiente
                    String estado = "Pendiente";
                    if (atendidas[i][j]) {
                        estado = "Atendida";
                    }
                    System.out.println("  " + hora + ":00 - " + nombres[i][j] + " (Exp. " + expedientes[i][j] + ") - " + motivos[i][j] + " - " + estado);
                }
            }
        }
    }

    static void buscarPaciente() {
        System.out.println("--- BUSCAR PACIENTE ---");
        System.out.println("Número de expediente:");
        int expediente = input.nextInt();
        input.nextLine();

        if (existePaciente(expediente) == false) {
            return;
        }

        // sus datos personales son los mismos en todas sus citas
        System.out.println("Nombre: " + nombres[filaEncontrada][columnaEncontrada]);
        System.out.println("Edad: " + edades[filaEncontrada][columnaEncontrada]);
        System.out.println("Teléfono: " + telefonos[filaEncontrada][columnaEncontrada]);
        System.out.println("Citas:");

        // recorremos toda la agenda y mostramos TODAS sus citas
        // (un paciente puede tener varias, pero en dias distintos)
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                if (expedientes[i][j] == expediente) {
                    int hora = 9 + j;
                    System.out.println("  " + NOMBRES_DIAS[i] + " " + hora
                            + ":00 - " + motivos[i][j]);
                }
            }
        }
    }

    static void actualizarPaciente() {
        System.out.println("--- ACTUALIZAR PACIENTE ---");
        System.out.println("Número de expediente:");
        int expediente = input.nextInt();
        input.nextLine();

        // si el paciente no existe, el metodo avisa y salimos con return
        if (existePaciente(expediente) == false) {
            return;
        }

        System.out.println("Nueva edad:");
        int nuevaEdad = input.nextInt();
        input.nextLine();
        System.out.println("Nuevo teléfono:");
        String nuevoTelefono = input.nextLine();

        // cambiamos los datos en TODAS las citas de ese paciente
        // para que no queden unas con datos viejos y otras con datos nuevos
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                if (expedientes[i][j] == expediente) {
                    edades[i][j] = nuevaEdad;
                    telefonos[i][j] = nuevoTelefono;
                }
            }
        }

        System.out.println("Datos actualizados correctamente.");
    }

    //  PERSONA 4
    static void cancelarCita() {
        System.out.println("--- CANCELAR CITA ---");

        // pedir el dia y la hora de la cita a cancelar
        // (se usa dia y hora porque un paciente puede tener varias citas)
        if (pedirDiaYHora() == false) {
            return;
        }
        int fila = filaCita;
        int columna = columnaCita;

        //hay una cita en ese horario? (expediente 0 = libre)
        if (expedientes[fila][columna] == 0) {
            System.out.println("No hay ninguna cita en ese horario.");
            return;
        }

        // si ya se atendio y cobro, no se puede cancelar
        if (atendidas[fila][columna]) {
            System.out.println("Esta cita ya fue atendida, no se puede cancelar.");
            return;
        }

        //mostramos los datos de la cita y pedimos confirmacion
        System.out.println("Cita encontrada:");
        mostrarDatosCita(fila, columna);
        System.out.println("¿Seguro que desea cancelar? (s/n):");
        String respuesta = input.nextLine();

        // solo se cancela si responde "s"
        if (respuesta.equals("s")) {
            expedientes[fila][columna] = 0;   // poner 0 deja el horario LIBRE otra vez
            citasCanceladas++;                // suma 1 al contador de estadisticas
            System.out.println("Cita cancelada. El horario quedó libre.");
        } else {
            System.out.println("No se canceló la cita.");
        }
    }

    //  PERSONA 5
    static void atenderYCobrar() {
        System.out.println("--- ATENDER Y COBRAR ---");

        // pedir el dia y la hora de la cita que se atendio
        if (pedirDiaYHora() == false) {
            return;
        }
        int fila = filaCita;
        int columna = columnaCita;

        // revisar que haya cita y que no se haya cobrado ya
        if (expedientes[fila][columna] == 0) {
            System.out.println("No hay ninguna cita en ese horario.");
            return;
        }

        if (atendidas[fila][columna]) {
            System.out.println("Esta cita ya fue atendida y cobrada.");
            return;
        }

        // el doctor decide cuanto se cobra (es distinto por paciente)
        System.out.println("Paciente: " + nombres[fila][columna]);
        System.out.println("Monto a cobrar:");
        double monto = input.nextDouble();
        input.nextLine();

        if (monto <= 0) {
            System.out.println("El monto debe ser mayor a 0.");
            return;
        }

        // descuento del 20% si tiene 60 años o mas
        double descuento = 0;
        if (edades[fila][columna] >= 60) {
            descuento = monto * 0.20;   // 20% = multiplicar por 0.20
        }

        // lo que realmente paga = monto menos el descuento
        double totalAPagar = monto - descuento;

        // imprimir el recibo (comprobante)
        System.out.println();
        System.out.println("========== RECIBO ==========");
        System.out.println("Consultorio Salud Fácil");
        mostrarDatosCita(fila, columna);
        System.out.println("Monto: $" + monto);
        System.out.println("Descuento: $" + descuento);
        System.out.println("TOTAL: $" + totalAPagar);
        System.out.println("============================");

        // marcar la cita como atendida y actualizar los contadores
        atendidas[fila][columna] = true;
        citasAtendidas++;
        dineroCobrado = dineroCobrado + totalAPagar;
        descuentoTotal = descuentoTotal + descuento;
    }

    static void mostrarEstadisticas() {
        // Pendientes = las que se agendaron y no se atendieron ni se cancelaron
        int citasPendientes = citasAgendadas - citasAtendidas - citasCanceladas;

        System.out.println();
        System.out.println("===== ESTADÍSTICAS =====");
        System.out.println("Citas agendadas: " + citasAgendadas);
        System.out.println("Citas atendidas: " + citasAtendidas);
        System.out.println("Citas canceladas: " + citasCanceladas);
        System.out.println("Citas pendientes: " + citasPendientes);
        System.out.println("Dinero cobrado: $" + dineroCobrado);
        System.out.println("Total descontado: $" + descuentoTotal);
        System.out.println("========================");
        System.out.println("Hasta luego.");
    }

    //  PERSONA 1
    public static void main(String[] args) {

        if (login()) {
            menu();
        }
        input.close();
    }
}