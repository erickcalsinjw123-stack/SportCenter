
import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Cliente } from '../models/cliente.model';
import { ClienteService } from '../services/cliente.service';

@Component({
  selector: 'app-cliente-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './cliente-list.html',
  styleUrl: './cliente-list.css'
})
export class ClienteList implements OnInit {

  private service = inject(ClienteService);
  private router = inject(Router);
  private cdr = inject(ChangeDetectorRef);

  clientes: Cliente[] = [];
  clientesFiltrados: Cliente[] = [];

  busqueda = '';
  cargando = false;
  mensaje = '';

  // Modal de consulta general
  mostrarModalConsultaGeneral = false;
  busquedaConsulta = '';

  get clientesConsultaFiltrados(): Cliente[] {
    const texto = this.busquedaConsulta.trim().toLowerCase();

    return this.clientes.filter(cliente =>
      `${cliente.idCliente} ${cliente.nombre} ${cliente.apellido} ${cliente.telefono} ${cliente.email}`
        .toLowerCase()
        .includes(texto)
    );
  }

  abrirConsultaGeneral(): void {
    this.busquedaConsulta = '';
    this.mostrarModalConsultaGeneral = true;
  }

  cerrarConsultaGeneral(): void {
    this.mostrarModalConsultaGeneral = false;
  }

  // Modal de consulta individual
  mostrarModalConsulta = false;
  clienteConsultado: Cliente | null = null;

  consultar(cliente: Cliente): void {
    this.clienteConsultado = cliente;
    this.mostrarModalConsulta = true;
  }

  cerrarConsulta(): void {
    this.mostrarModalConsulta = false;
    this.clienteConsultado = null;
  }

  // Modal de eliminación
  mostrarModalEliminar = false;
  clienteSeleccionado: Cliente | null = null;
  eliminando = false;

  abrirModalEliminar(cliente: Cliente): void {
    this.clienteSeleccionado = cliente;
    this.mostrarModalEliminar = true;
  }

  cerrarModalEliminar(): void {
    if (this.eliminando) return;

    this.mostrarModalEliminar = false;
    this.clienteSeleccionado = null;
  }

  confirmarEliminacion(): void {
    if (!this.clienteSeleccionado || this.eliminando) return;

    this.eliminando = true;
    const id = this.clienteSeleccionado.idCliente;

    this.service.eliminar(id).subscribe({
      next: () => {
        this.mensaje = 'Cliente eliminado correctamente.';

        this.mostrarModalEliminar = false;
        this.clienteSeleccionado = null;
        this.eliminando = false;

        this.cargar();
      },
      error: error => {
        if (error.status === 409) {
          this.mensaje =
            'No se puede eliminar este cliente porque tiene reservas registradas.';
        } else if (error.status === 404) {
          this.mensaje = 'El cliente ya no existe.';
        } else {
          this.mensaje =
            'No se pudo eliminar el cliente. Inténtalo nuevamente.';
        }

        this.eliminando = false;
        this.cdr.markForCheck();
      }
    });
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.cargando = true;
    this.mensaje = '';

    this.service.listar().subscribe({
      next: datos => {
        this.clientes = datos;
        this.filtrar();
        this.cargando = false;
        this.cdr.markForCheck();
      },
      error: () => {
        this.mensaje = 'No se pudieron cargar los clientes.';
        this.cargando = false;
        this.cdr.markForCheck();
      }
    });
  }

  filtrar(): void {
    const texto = this.busqueda.toLowerCase().trim();

    this.clientesFiltrados = this.clientes.filter(c =>
      `${c.nombre} ${c.apellido} ${c.telefono} ${c.email} ${c.idCliente}`
        .toLowerCase()
        .includes(texto)
    );
  }

  agregar(): void {
    this.router.navigate(['/recepcion/clientes/nuevo']);
  }

  modificar(cliente: Cliente): void {
    this.router.navigate(['/recepcion/clientes/editar', cliente.idCliente]);
  }
}
