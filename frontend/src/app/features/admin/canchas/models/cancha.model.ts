export interface Cancha {
  idCancha: number;
  nombre: string;
  precioHora: number;
  estado: 'DISPONIBLE' | 'MANTENIMIENTO';
  totalReservas?: number;
}

export interface CanchaRequest {
  nombre: string;
  precioHora: number;
  estado: 'DISPONIBLE' | 'MANTENIMIENTO';
}