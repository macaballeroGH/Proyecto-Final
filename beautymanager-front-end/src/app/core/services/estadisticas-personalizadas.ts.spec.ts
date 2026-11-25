import { TestBed } from '@angular/core/testing';

import { EstadisticasPersonalizadas } from './estadisticas-personalizadas';

describe('EstadisticasPersonalizadas', () => {
  let service: EstadisticasPersonalizadas;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(EstadisticasPersonalizadas);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
