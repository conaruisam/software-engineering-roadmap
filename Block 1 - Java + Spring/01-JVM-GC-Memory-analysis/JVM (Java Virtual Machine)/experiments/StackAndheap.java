package experiments;
public class StackAndheap {
    public static void main(String[] args) {
        // La variable local y el valor primitivo viven en el stack.
        int edad = 25;

        // La referencia "persona" vive en el stack.
        // El objeto Persona y sus atributos viven en el heap.
        Persona persona = new Persona("Ana", edad);

        System.out.println(persona);

        Persona otraPersona = persona;
        otraPersona.nombre = "Carlos";
        // Carlos: ambas referencias apuntan al mismo objeto
        System.out.println(persona.nombre); 
    }

    static class Persona {
        String nombre;
        int edad;

        Persona(String nombre, int edad) {
            this.nombre = nombre;
            this.edad = edad;
        }

        @Override
        public String toString() {
            return "Persona[nombre=" + nombre + ", edad=" + edad + "]";
        }
    }
}
