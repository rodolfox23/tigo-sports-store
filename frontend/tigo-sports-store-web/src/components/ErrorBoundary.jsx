import { Component } from 'react';
import { Link } from 'react-router-dom';
import { paths } from '../routes/paths';

export class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  componentDidCatch(error, errorInfo) {
    console.error('Unhandled UI error', error, errorInfo);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="page error-page">
          <h1>Algo salió mal</h1>
          <p>Recarga la página o vuelve al catálogo.</p>
          <Link to={paths.catalog} className="btn btn-primary">Ir al catálogo</Link>
        </div>
      );
    }

    return this.props.children;
  }
}
