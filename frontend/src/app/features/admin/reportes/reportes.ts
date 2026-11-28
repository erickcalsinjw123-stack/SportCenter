import { ChangeDetectorRef, Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { Reserva } from '../../recepcion/reservas/models/reserva.model';
import { ReservaService } from '../../recepcion/reservas/services/reserva.service';
import { Pago } from '../../recepcion/pagos/models/pago.model';
import { PagoService } from '../../recepcion/pagos/services/pago.service';

import { Cancha } from '../canchas/models/cancha.model';
import { CanchaService } from '../canchas/services/cancha.service';

type SeccionReporte = 'general' | 'indicadores' | 'canceladas' | 'financiero' | 'diasSemana';

interface IngresoDia {
  fecha: string;
  ingreso: number;
  operaciones: number;
  promedio: number;
}

interface DemandaCancha {
  cancha: string;
  cantidad: number;
  ingresos: number;
  porcentaje: number;
}

interface IngresoMetodo {
  metodo: string;
  operaciones: number;
  total: number;
  promedio: number;
}

interface CancelacionCancha {
  cancha: string;
  cantidad: number;
  porcentaje: number;
}

interface EstadoReservaResumen {
  estado: string;
  cantidad: number;
  porcentaje: number;
}

interface AnalisisDiaSemana {
  dia: string;
  cantidad: number;
  maximo: number;
  minimo: number;
  promedio: number;
}

@Component({
  selector: 'app-reportes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reportes.html',
  styleUrl: './reportes.css'
})

export class Reportes {
  private reservaService = inject(ReservaService);
  private pagoService = inject(PagoService);
  private cdr = inject(ChangeDetectorRef);
  private canchaService = inject(CanchaService);

  reservasPeriodo: Reserva[] = [];
  pagosPeriodo: Pago[] = [];
  canchas: Cancha[] = [];

  fechaInicio = '';
  fechaFin = '';

  estadoFiltro = 'TODAS';
  busqueda = '';

  cargando = false;
  consultado = false;

  mensaje = '';
  errorFecha = '';

  seccionActiva: SeccionReporte = 'general';

  // INDICADORES DE RESERVAS
  totalReservas = 0;
  reservasConfirmadas = 0;
  reservasCanceladas = 0;
  porcentajeCanceladas = 0;

  // INDICADORES FINANCIEROS
  ingresosTotales = 0;
  totalRecaudado = 0;

  totalPagos = 0;
  pagosCompletados = 0;
  pagosPendientes = 0;

  ingresoPromedio = 0;

  // INGRESOS POR FECHA
  ingresosPorDia: IngresoDia[] = [];

  diaMayorIngreso = 'Sin datos';
  montoDiaMayorIngreso = 0;

  // ANÁLISIS DE RESERVAS POR DÍA DE LA SEMANA
  analisisDiasSemana: AnalisisDiaSemana[] = [];

  diaMayorPromedio = 'Sin datos';
  mayorPromedioReservas = 0;

  diaMenorPromedio = 'Sin datos';
  menorPromedioReservas = 0;

  promedioDiarioGeneral = 0;

  // DEMANDA DE CANCHAS
  demandaPorCancha: DemandaCancha[] = [];

  canchaMasAlquilada = 'Sin datos';
  cantidadCanchaMasAlquilada = 0;

  // INGRESOS POR MÉTODO
  ingresosPorMetodo: IngresoMetodo[] = [];

  // CANCELACIONES
  reservasCanceladasPorCancha: CancelacionCancha[] = [];
  reservasPorEstado: EstadoReservaResumen[] = [];

  // FILTRO DE RESERVAS
  get reservasFiltradas(): Reserva[] {
    const texto = this.busqueda.trim().toLowerCase();

    return this.reservasPeriodo.filter(r => {
      const coincideEstado =
        this.estadoFiltro === 'TODAS' ||
        r.estado === this.estadoFiltro;

      const coincideTexto =
        !texto ||
        String(r.idReserva).includes(texto) ||
        (r.nombreCliente || '').toLowerCase().includes(texto) ||
        (r.nombreCancha || '').toLowerCase().includes(texto);

      return coincideEstado && coincideTexto;
    });
  }

  // LISTA DE RESERVAS CANCELADAS
  get reservasCanceladasLista(): Reserva[] {
    return this.reservasPeriodo.filter(
      r => r.estado === 'CANCELADA'
    );
  }

  // LISTA DE PAGOS COMPLETADOS
  get pagosCompletadosLista(): Pago[] {
    return this.pagosPeriodo.filter(
      p => (p.estado || '').trim().toUpperCase() === 'COMPLETADO'
    );
  }

  // CAMBIAR REPORTE
  cambiarSeccion(seccion: SeccionReporte): void {
    this.seccionActiva = seccion;
  }

  // VALIDAR FECHAS
  validarFechas(): boolean {
    this.errorFecha = '';
    this.mensaje = '';

    if (!this.fechaInicio || !this.fechaFin) {
      this.errorFecha =
        'Debes seleccionar una fecha inicial y una fecha final.';
      return false;
    }

    if (
      !this.esFechaValida(this.fechaInicio) ||
      !this.esFechaValida(this.fechaFin)
    ) {
      this.errorFecha = 'Las fechas ingresadas no son válidas.';
      return false;
    }

    if (this.fechaFin < this.fechaInicio) {
      this.errorFecha =
        'La fecha final no puede ser anterior a la fecha inicial.';
      return false;
    }

    return true;
  }

  private esFechaValida(valor: string): boolean {
    const partes = valor.split('-').map(Number);

    if (
      partes.length !== 3 ||
      partes.some(n => !Number.isInteger(n))
    ) {
      return false;
    }

    const [anio, mes, dia] = partes;
    const fecha = new Date(anio, mes - 1, dia);

    return (
      fecha.getFullYear() === anio &&
      fecha.getMonth() === mes - 1 &&
      fecha.getDate() === dia
    );
  }

  // CONSULTAR INFORMACIÓN
  consultar(): void {
    if (!this.validarFechas()) {
      this.consultado = false;
      return;
    }

    this.cargando = true;
    this.consultado = false;
    this.mensaje = '';

    forkJoin({
      reservas: this.reservaService.listar(),
      pagos: this.pagoService.listar(),
      canchas: this.canchaService.listar()
    }).subscribe({

      next: datos => {
        this.canchas = datos.canchas ?? [];
        this.reservasPeriodo = (datos.reservas ?? [])
          .filter(r => this.estaDentroDelPeriodo(r.fechaInicio));

        const reservas = datos.reservas ?? [];

        // Crear un mapa para encontrar reservas más rápido
        const reservasMap = new Map(
          reservas.map(r => [r.idReserva, r])
        );

        this.pagosPeriodo = (datos.pagos ?? []).filter(p => {
          const reserva = reservasMap.get(p.idReserva);

          const fechaReferencia = reserva?.fechaInicio;

          return !!fechaReferencia &&
            this.estaDentroDelPeriodo(fechaReferencia);
        });

        this.calcularEstadisticas();
        this.calcularAnalisisDiasSemana();

        this.consultado = true;
        this.cargando = false;

        this.cdr.markForCheck();
      },

      error: error => {
        console.error('Error al consultar reportes:', error);

        this.mensaje =
          'No se pudieron cargar los reportes. Verifica la conexión y los permisos de acceso.';

        this.consultado = false;
        this.cargando = false;

        this.cdr.markForCheck();
      }
    });
  }

  // CALCULAR MÁXIMOS, MÍNIMOS Y PROMEDIOS
  private calcularAnalisisDiasSemana(): void {

    const dias = [
      'Domingo',
      'Lunes',
      'Martes',
      'Miércoles',
      'Jueves',
      'Viernes',
      'Sábado'
    ];

    // Guardar las reservas de cada fecha
    const reservasPorFecha = new Map<string, number>();

    const [anioInicio, mesInicio, diaInicio] =
      this.fechaInicio.split('-').map(Number);

    const [anioFin, mesFin, diaFin] =
      this.fechaFin.split('-').map(Number);

    const inicio = new Date(anioInicio, mesInicio - 1, diaInicio);
    const fin = new Date(anioFin, mesFin - 1, diaFin);

    // Inicializar todas las fechas con cero reservas
    const fechaActual = new Date(inicio);

    while (fechaActual <= fin) {

      const anio = fechaActual.getFullYear();
      const mes = String(fechaActual.getMonth() + 1).padStart(2, '0');
      const dia = String(fechaActual.getDate()).padStart(2, '0');

      const fechaTexto = `${anio}-${mes}-${dia}`;

      reservasPorFecha.set(fechaTexto, 0);

      fechaActual.setDate(fechaActual.getDate() + 1);
    }

    // Contar reservas por fecha de inicio
    this.reservasPeriodo.forEach(reserva => {

      if (!reserva.fechaInicio) return;

      const fecha = reserva.fechaInicio.slice(0, 10);

      if (reservasPorFecha.has(fecha)) {
        reservasPorFecha.set(
          fecha,
          (reservasPorFecha.get(fecha) || 0) + 1
        );
      }
    });

    // Agrupar las cantidades según el día de la semana
    const cantidadesPorDia: number[][] =
      Array.from({ length: 7 }, () => []);

    reservasPorFecha.forEach((cantidad, fechaTexto) => {

      const [anio, mes, dia] = fechaTexto.split('-').map(Number);

      const fecha = new Date(anio, mes - 1, dia);

      cantidadesPorDia[fecha.getDay()].push(cantidad);
    });

    // Calcular total, máximo, mínimo y promedio
    this.analisisDiasSemana = [1, 2, 3, 4, 5, 6, 0].map(indice => {

      const cantidades = cantidadesPorDia[indice];

      const total = cantidades.reduce(
        (suma, cantidad) => suma + cantidad, 0
      );

      const maximo = cantidades.length
        ? Math.max(...cantidades)
        : 0;

      const diasConReservas = cantidades.filter(cantidad => cantidad > 0);

      const minimo = diasConReservas.length
        ? Math.min(...diasConReservas)
        : 0;

      const promedio = cantidades.length
        ? total / cantidades.length
        : 0;

      return {
        dia: dias[indice],
        cantidad: total,
        maximo,
        minimo,
        promedio
      };
    });

    // Día con mayor promedio
    const mayor = [...this.analisisDiasSemana]
      .filter(d => cantidadesPorDia[dias.indexOf(d.dia)].length > 0)
      .sort((a, b) => b.promedio - a.promedio)[0];

    this.diaMayorPromedio = mayor
      ? mayor.dia
      : 'Sin datos';

    this.mayorPromedioReservas = mayor
      ? mayor.promedio
      : 0;

    // Día con menor promedio
    const menor = [...this.analisisDiasSemana]
      .filter(d => cantidadesPorDia[dias.indexOf(d.dia)].length > 0)
      .sort((a, b) => a.promedio - b.promedio)[0];

    this.diaMenorPromedio = menor
      ? menor.dia
      : 'Sin datos';

    this.menorPromedioReservas = menor
      ? menor.promedio
      : 0;

    // Promedio general de reservas por día calendario
    const totalDias = cantidadesPorDia.reduce(
      (suma, cantidades) => suma + cantidades.length, 0
    );

    this.promedioDiarioGeneral = totalDias
      ? this.reservasPeriodo.length / totalDias
      : 0;
  }

  // VERIFICAR SI LA FECHA PERTENECE AL PERIODO
  private estaDentroDelPeriodo(fechaValor: string): boolean {
    if (!fechaValor) return false;

    const fechaTexto = fechaValor.slice(0, 10);

    return (
      this.esFechaValida(fechaTexto) &&
      fechaTexto >= this.fechaInicio &&
      fechaTexto <= this.fechaFin
    );
  }

  // CALCULAR TODOS LOS INDICADORES
  private calcularEstadisticas(): void {
    const reservas = this.reservasPeriodo;
    const pagos = this.pagosPeriodo;

    const confirmadas = reservas.filter(
      r => r.estado === 'CONFIRMADA'
    );

    const canceladas = reservas.filter(
      r => r.estado === 'CANCELADA'
    );

    const completados = pagos.filter(
      p => p.estado === 'COMPLETADO'
    );

    const pendientes = pagos.filter(
      p => p.estado === 'PENDIENTE'
    );

    // RESERVAS
    this.totalReservas = reservas.length;
    this.reservasConfirmadas = confirmadas.length;
    this.reservasCanceladas = canceladas.length;

    this.porcentajeCanceladas = reservas.length
      ? canceladas.length * 100 / reservas.length
      : 0;

    // RESERVAS POR ESTADO
    const estados = new Map<string, number>();

    reservas.forEach(r => {
      estados.set(
        r.estado,
        (estados.get(r.estado) || 0) + 1
      );
    });

    this.reservasPorEstado = Array.from(estados.entries())
      .map(([estado, cantidad]) => ({
        estado,
        cantidad,
        porcentaje: reservas.length
          ? cantidad * 100 / reservas.length
          : 0
      }))
      .sort((a, b) => b.cantidad - a.cantidad);

    // PAGOS
    this.totalPagos = pagos.length;
    this.pagosCompletados = completados.length;
    this.pagosPendientes = pendientes.length;

    this.ingresosTotales = completados.reduce(
      (s, p) => s + (Number(p.monto) || 0),
      0
    );

    this.totalRecaudado = this.ingresosTotales;

    this.ingresoPromedio = completados.length
      ? this.ingresosTotales / completados.length
      : 0;


    // INGRESOS POR FECHA

    const ingresosMap = new Map<
      string,
      { ingreso: number; operaciones: number }
    >();

    const reservasMap = new Map(
      reservas.map(r => [r.idReserva, r])
    );

    completados.forEach(p => {

      const reserva = reservasMap.get(p.idReserva);
      const fechaReferencia = reserva?.fechaInicio;

      if (!fechaReferencia) return;

      const fecha = fechaReferencia.slice(0, 10);

      const actual = ingresosMap.get(fecha) || {
        ingreso: 0,
        operaciones: 0
      };

      actual.ingreso += Number(p.monto) || 0;
      actual.operaciones++;

      ingresosMap.set(fecha, actual);
    });

    this.ingresosPorDia = Array.from(ingresosMap.entries())
      .map(([fecha, datos]) => ({
        fecha,
        ingreso: datos.ingreso,
        operaciones: datos.operaciones,
        promedio: datos.operaciones
          ? datos.ingreso / datos.operaciones
          : 0
      }))
      .sort((a, b) => b.ingreso - a.ingreso);

    // DÍA DE MAYOR INGRESO
    const mejorDia = this.ingresosPorDia[0];

    this.diaMayorIngreso = mejorDia
      ? this.formatearFecha(mejorDia.fecha)
      : 'Sin datos';

    this.montoDiaMayorIngreso = mejorDia
      ? mejorDia.ingreso
      : 0;

    // DEMANDA DE CANCHAS

    const demandaMap = new Map<string, number>();
    const ingresosCanchaMap = new Map<string, number>();

    // Inicializar todas las canchas, incluso las que no tienen reservas
    this.canchas.forEach(cancha => {
      demandaMap.set(cancha.nombre, 0);
      ingresosCanchaMap.set(cancha.nombre, 0);
    });

    // Contar reservas confirmadas
    confirmadas.forEach(r => {
      const nombre = r.nombreCancha || `Cancha ${r.idCancha}`;

      demandaMap.set(
        nombre,
        (demandaMap.get(nombre) || 0) + 1
      );
    });

    // Sumar ingresos de pagos completados
    completados.forEach(p => {
      const nombre = p.nombreCancha;

      if (nombre) {
        ingresosCanchaMap.set(
          nombre,
          (ingresosCanchaMap.get(nombre) || 0) +
          (Number(p.monto) || 0)
        );
      }
    });

    // Construir el ranking con todas las canchas
    this.demandaPorCancha = Array.from(demandaMap.entries())
      .map(([cancha, cantidad]) => ({
        cancha,
        cantidad,
        ingresos: ingresosCanchaMap.get(cancha) || 0,
        porcentaje: confirmadas.length
          ? cantidad * 100 / confirmadas.length
          : 0
      }))
      .sort((a, b) => b.cantidad - a.cantidad);

    // Cancha más alquilada
    const mejorCancha = this.demandaPorCancha[0];

    this.canchaMasAlquilada =
      mejorCancha && mejorCancha.cantidad > 0
        ? mejorCancha.cancha
        : 'Sin datos';

    this.cantidadCanchaMasAlquilada =
      mejorCancha?.cantidad || 0;

    // INGRESOS POR MÉTODO DE PAGO
    const metodosMap = new Map<
      string,
      { total: number; operaciones: number }
    >();

    completados.forEach(p => {
      const metodo = p.metodo || 'No especificado';

      const actual = metodosMap.get(metodo) || {
        total: 0,
        operaciones: 0
      };

      actual.total += Number(p.monto) || 0;
      actual.operaciones++;

      metodosMap.set(metodo, actual);
    });

    this.ingresosPorMetodo = Array.from(metodosMap.entries())
      .map(([metodo, datos]) => ({
        metodo,
        operaciones: datos.operaciones,
        total: datos.total,
        promedio: datos.operaciones
          ? datos.total / datos.operaciones
          : 0
      }))
      .sort((a, b) => b.total - a.total);

    // CANCELACIONES POR CANCHA
    const cancelacionesMap = new Map<string, number>();

    canceladas.forEach(r => {
      const nombre = r.nombreCancha || `Cancha ${r.idCancha}`;

      cancelacionesMap.set(
        nombre,
        (cancelacionesMap.get(nombre) || 0) + 1
      );
    });

    this.reservasCanceladasPorCancha =
      Array.from(cancelacionesMap.entries())
        .map(([cancha, cantidad]) => ({
          cancha,
          cantidad,
          porcentaje: canceladas.length
            ? cantidad * 100 / canceladas.length
            : 0
        }))
        .sort((a, b) => b.cantidad - a.cantidad);
  }

  // FORMATEAR FECHA
  private formatearFecha(fecha: string): string {
    const [anio, mes, dia] = fecha.split('-').map(Number);

    return new Date(anio, mes - 1, dia)
      .toLocaleDateString('es-PE');
  }

  // LIMPIAR FILTROS
  limpiarFiltros(): void {
    this.fechaInicio = '';
    this.fechaFin = '';

    this.estadoFiltro = 'TODAS';
    this.busqueda = '';

    this.errorFecha = '';
    this.mensaje = '';

    this.consultado = false;

    this.reservasPeriodo = [];
    this.pagosPeriodo = [];

    this.reiniciarEstadisticas();

    this.analisisDiasSemana = [];

    this.diaMayorPromedio = 'Sin datos';
    this.mayorPromedioReservas = 0;

    this.diaMenorPromedio = 'Sin datos';
    this.menorPromedioReservas = 0;

    this.promedioDiarioGeneral = 0;
  }

  // REINICIAR INDICADORES
  private reiniciarEstadisticas(): void {
    this.totalReservas = 0;
    this.reservasConfirmadas = 0;
    this.reservasCanceladas = 0;
    this.porcentajeCanceladas = 0;

    this.ingresosTotales = 0;
    this.totalRecaudado = 0;

    this.totalPagos = 0;
    this.pagosCompletados = 0;
    this.pagosPendientes = 0;

    this.ingresoPromedio = 0;

    this.ingresosPorDia = [];

    this.diaMayorIngreso = 'Sin datos';
    this.montoDiaMayorIngreso = 0;

    this.demandaPorCancha = [];

    this.canchaMasAlquilada = 'Sin datos';
    this.cantidadCanchaMasAlquilada = 0;

    this.ingresosPorMetodo = [];
    this.reservasCanceladasPorCancha = [];
    this.reservasPorEstado = [];
  }

  // IMPRIMIR O GUARDAR COMO PDF EL REPORTE SELECCIONADO
  generarPDF(): void {
    if (!this.consultado) {
      this.mensaje =
        'Primero debes consultar un periodo para generar el PDF.';
      return;
    }

    const reporte = document.querySelector(
      '.reporte-pantalla.activa'
    ) as HTMLElement | null;

    if (!reporte) {
      this.mensaje = 'No se encontró el reporte seleccionado.';
      return;
    }

    // Imprime desde la misma ventana.
    // En el diálogo del navegador se puede elegir "Guardar como PDF".
    this.mensaje = '';
    window.print();
  }
}
