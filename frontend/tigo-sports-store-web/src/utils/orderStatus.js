export const ORDER_STATUS_ES = {
  CREATED: 'Creada',
  CONFIRMED: 'Confirmada',
  PROCESSING: 'En proceso',
  DELIVERED: 'Entregada',
  CANCELLED: 'Cancelada',
};

export function translateOrderStatus(status) {
  return ORDER_STATUS_ES[status] || status;
}
