package smartmarket.atencion;

import smartmarket.modelo.Cliente;

public class ColaClientes {
    private static class Nodo {
        Cliente cliente;
        Nodo siguiente;

        Nodo(Cliente cliente) {
            this.cliente = cliente;
        }
    }

    private Nodo frente;
    private Nodo fin;

    public ColaClientes() {
        frente = null;
        fin = null;
    }

    public boolean enqueue(Cliente cliente) {
        if (cliente == null) {
            return false;
        }
        if (cliente.getEstado() != Cliente.EstadoCliente.COMPRANDO) {
            return false;
        }
        Nodo actual = frente;
        while (actual != null) {
            if (actual.cliente == cliente || actual.cliente.getCodigo().equals(cliente.getCodigo())) {
                return false;
            }
            actual = actual.siguiente;
        }

        cliente.setEstado(Cliente.EstadoCliente.EN_COLA);
        Nodo nuevo = new Nodo(cliente);

        if (frente == null) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        return true;
    }

    public Cliente dequeue() {
        if (frente == null) {
            return null;
        }
        Cliente cliente = frente.cliente;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        return cliente;
    }

    public Cliente peek() {
        if (frente == null) {
            return null;
        }
        return frente.cliente;
    }

    public boolean isEmpty() {
        return frente == null;
    }

    public String mostrarCola() {
        if (isEmpty()) {
            return "Cola vacía";
        }
        StringBuilder sb = new StringBuilder();
        Nodo actual = frente;
        while (actual != null) {
            sb.append(actual.cliente.getCodigo())
                    .append(" - ")
                    .append(actual.cliente.getNombre())
                    .append("\n");
            actual = actual.siguiente;
        }
        return sb.toString();
    }
}
