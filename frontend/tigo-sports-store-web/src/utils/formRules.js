export const registerRules = {
  firstName: { required: true, minLength: 2, maxLength: 100 },
  lastName: { required: true, minLength: 2, maxLength: 100 },
  shippingAddress: { required: true, minLength: 5, maxLength: 255 },
  email: { required: true, email: true, maxLength: 150 },
  birthDate: { required: true, adult: true },
  password: { required: true, strongPassword: true, maxLength: 72 },
};

export const loginRules = {
  email: { required: true, email: true, maxLength: 150 },
  password: { required: true, minLength: 8, maxLength: 72 },
};

export const profileRules = {
  firstName: { required: true, minLength: 2, maxLength: 100 },
  lastName: { required: true, minLength: 2, maxLength: 100 },
  shippingAddress: { required: true, minLength: 5, maxLength: 255 },
  birthDate: { required: true, adult: true },
};

export const cartRules = {
  quantity: { required: true, quantity: true },
};

export const checkoutRules = {
  shippingAddress: { required: true, minLength: 5, maxLength: 255 },
};

export const forgotPasswordRules = {
  email: { required: true, email: true, maxLength: 150 },
};

export const resetPasswordRules = {
  password: { required: true, strongPassword: true, maxLength: 72 },
  confirmPassword: { required: true, minLength: 8, maxLength: 72 },
};
