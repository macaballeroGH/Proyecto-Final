import { TestBed } from '@angular/core/testing';

import { BancoSimulado } from './banco-simulado';

describe('BancoSimulado', () => {
  let service: BancoSimulado;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(BancoSimulado);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
