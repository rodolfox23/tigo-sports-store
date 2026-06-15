const API_MESSAGES_ES = {
  'This field is required.': 'Este campo es obligatorio.',
  'Email format is invalid.': 'El formato del correo no es válido.',
  'Invalid credentials.': 'Credenciales inválidas.',
  'Password must have at least 8 characters, including uppercase, lowercase and number.':
    'La contraseña debe tener al menos 8 caracteres, con mayúscula, minúscula y número.',
  'User must be at least 18 years old.': 'Debes ser mayor de 18 años.',
  'Quantity must be between 1 and 99.': 'La cantidad debe estar entre 1 y 99.',
  'Maximum length exceeded.': 'Se superó la longitud máxima.',
  'Product not found.': 'Producto no encontrado.',
  'User not found.': 'Usuario no encontrado.',
  'Cart not found.': 'Carrito no encontrado.',
  'Cart item not found.': 'Artículo del carrito no encontrado.',
  'Order not found.': 'Orden no encontrada.',
  'Insufficient stock available.': 'Stock insuficiente.',
  'Cart is empty.': 'El carrito está vacío.',
  'Email already registered.': 'El correo ya está registrado.',
  'Data integrity constraint violated.': 'Conflicto de datos (por ejemplo, correo ya registrado).',
  'You are not allowed to perform this operation.': 'Operación no autorizada.',
  'Request failed.': 'La solicitud falló.',
  'Request timed out. Please try again.': 'Tiempo de espera agotado. Intenta de nuevo.',
  'An unexpected error occurred.': 'Ocurrió un error inesperado.',
  'If the email exists, password reset instructions have been sent.':
    'Si el correo existe, se enviaron instrucciones para restablecer la contraseña.',
  'Password has been reset successfully.': 'Contraseña restablecida correctamente.',
  'Password reset token is invalid or expired.':
    'El enlace de recuperación no es válido o expiró.',
};

export function translateApiMessage(message) {
  if (!message) return 'Ocurrió un error.';
  return API_MESSAGES_ES[message] || message;
}
