import { TestBed } from '@angular/core/testing';

import { MotivoReintegro } from './motivo-reintegro';

describe('MotivoReintegro', () => {
  let service: MotivoReintegro;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MotivoReintegro);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
