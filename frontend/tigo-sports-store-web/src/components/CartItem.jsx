import { formatCurrency } from '../utils/formatCurrency';

export function CartItem({ item, onUpdate, onRemove, updating }) {
  return (
    <div className="cart-item">
      <div>
        <h4>{item.productName}</h4>
        <p>{formatCurrency(item.unitPrice)} c/u</p>
      </div>
      <div className="cart-item-controls">
        <input
          type="number"
          min="1"
          max="99"
          value={item.quantity}
          disabled={updating}
          onChange={(e) => onUpdate(item.id, Number(e.target.value))}
        />
        <strong>{formatCurrency(item.subtotal)}</strong>
        <button type="button" className="btn btn-danger" disabled={updating} onClick={() => onRemove(item.id)}>
          Quitar
        </button>
      </div>
    </div>
  );
}
