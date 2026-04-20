import java.util.*;

public class Main {

    static ArrayList<Estudiante> estudiantes = new ArrayList<>();
    static ArrayList<Laboratorio> laboratorios = new ArrayList<>();
    static ArrayList<Reserva> reservas = new ArrayList<>();
    static Queue<Reserva> listaEspera = new LinkedList<>();

    static Scanner sc = new Scanner(System.in);

    static String[] horarios = {
        "08:00am-10:00am",
        "10:00am-12:00pm",
        "12:00pm-02:00pm",
        "02:00pm-04:00pm",
        "04:00pm-06:00pm"
    };

    public static void main(String[] args) {

        int op;

        do {
            System.out.println("\nLab scheduler");
            System.out.println("1: Registrar estudiante");
            System.out.println("2: Registrar laboratorio");
            System.out.println("3: Hacer reserva");
            System.out.println("4: Cancelar reserva");
            System.out.println("5: Ver reservas");
            System.out.println("6: Ver lista espera");
            System.out.println("0: Salir");
            System.out.print("Seleccione opcion: ");
            op = sc.nextInt();
            sc.nextLine();

            switch (op) {
                case 1:
                    regEst();
                    break;
                case 2:
                    regLab();
                    break;
                case 3:
                    reservar();
                    break;
                case 4:
                    cancelar();
                    break;
                case 5:
                    verReservas();
                    break;
                case 6:
                    verEspera();
                    break;
            }

        } while (op != 0);
    }

    static void regEst() {
        System.out.print("Id: ");
        String id = sc.nextLine();

        for (Estudiante e : estudiantes) {
            if (e.getId().equals(id)) {
                System.out.println("Ya existe");
                return;
            }
        }

        System.out.print("Nombre: ");
        String nom = sc.nextLine();
        System.out.print("Carrera: ");
        String car = sc.nextLine();
        System.out.print("Nivel: ");
        int niv = sc.nextInt();
        sc.nextLine();

        estudiantes.add(new Estudiante(id, nom, car, niv));
        System.out.println("Guardado");
    }

    static void regLab() {
        System.out.print("Id: ");
        String id = sc.nextLine();
        System.out.print("Nombre: ");
        String nom = sc.nextLine();
        System.out.print("Capacidad: ");
        int cap = sc.nextInt();
        sc.nextLine();

        laboratorios.add(new Laboratorio(id, nom, cap));
        System.out.println("Guardado");
    }

    static void reservar() {
        System.out.print("Id estudiante: ");
        String idE = sc.nextLine();

        Estudiante e = buscarEst(idE);
        if (e == null) {
            System.out.println("No existe");
            return;
        }

        System.out.print("Id laboratorio: ");
        String idL = sc.nextLine();

        Laboratorio l = buscarLab(idL);
        if (l == null) {
            System.out.println("No existe");
            return;
        }

        verHorarios(l);
        String h = elegirHorario();

        int oc = contar(l, h);

        if (oc < l.getCapacidad()) {
            reservas.add(new Reserva(e, l, h));
            System.out.println("Confirmado");
        } else {
            listaEspera.add(new Reserva(e, l, h));
            System.out.println("En espera");
        }
    }

    static void cancelar() {
        System.out.print("Id estudiante: ");
        String idE = sc.nextLine();

        System.out.print("Id laboratorio: ");
        String idL = sc.nextLine();

        ArrayList<Reserva> lista = new ArrayList<>();

        for (Reserva r : reservas) {
            if (r.getEstudiante().getId().equals(idE) &&
                r.getLaboratorio().getId().equals(idL)) {
                lista.add(r);
            }
        }

        if (lista.isEmpty()) {
            System.out.println("Sin reservas");
            return;
        }

        System.out.println("Horarios:");
        for (int i = 0; i < lista.size(); i++) {
            System.out.println((i + 1) + ": " + lista.get(i).getHorario());
        }

        System.out.print("Seleccione opcion: ");
        int op = sc.nextInt();
        sc.nextLine();

        if (op < 1 || op > lista.size()) {
            System.out.println("Error");
            return;
        }

        Reserva elim = lista.get(op - 1);
        reservas.remove(elim);
        System.out.println("Eliminado");

        if (!listaEspera.isEmpty()) {
            Reserva sig = listaEspera.poll();
            reservas.add(sig);
            System.out.println("Asignado desde espera");
        }
    }

    static void verReservas() {
        System.out.println("\nReservas:");
        for (Reserva r : reservas) {
            System.out.println(
                "Id: " + r.getEstudiante().getId() +
                " | Nombre: " + r.getEstudiante().getNombre() +
                " | Laboratorio: " + r.getLaboratorio().getNombre() +
                " | Horario: " + r.getHorario()
            );
        }
    }

    static void verEspera() {
        System.out.println("\nLista espera:");
        for (Reserva r : listaEspera) {
            System.out.println(
                "Id: " + r.getEstudiante().getId() +
                " | Nombre: " + r.getEstudiante().getNombre() +
                " | Laboratorio: " + r.getLaboratorio().getNombre() +
                " | Horario: " + r.getHorario()
            );
        }
    }

    static Estudiante buscarEst(String id) {
        for (Estudiante e : estudiantes) {
            if (e.getId().equals(id)) return e;
        }
        return null;
    }

    static Laboratorio buscarLab(String id) {
        for (Laboratorio l : laboratorios) {
            if (l.getId().equals(id)) return l;
        }
        return null;
    }

    static int contar(Laboratorio l, String h) {
        int c = 0;
        for (Reserva r : reservas) {
            if (r.getLaboratorio().getId().equals(l.getId()) &&
                r.getHorario().equals(h)) {
                c++;
            }
        }
        return c;
    }

    static void verHorarios(Laboratorio l) {
        System.out.println("Horarios:");
        for (int i = 0; i < horarios.length; i++) {
            int oc = contar(l, horarios[i]);
            int disp = l.getCapacidad() - oc;

            System.out.println((i + 1) + ": " + horarios[i] + " cupos: " + disp);
        }
    }

    static String elegirHorario() {
        System.out.print("Seleccione opcion: ");
        int op = sc.nextInt();
        sc.nextLine();

        if (op < 1 || op > horarios.length) {
            return elegirHorario();
        }

        return horarios[op - 1];
    }
}