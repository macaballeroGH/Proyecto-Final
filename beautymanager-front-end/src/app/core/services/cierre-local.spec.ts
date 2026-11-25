import { TestBed } from '@angular/core/testing';

import { CierreLocal } from './cierre-local';

describe('CierreLocal', () => {
  let service: CierreLocal;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CierreLocal);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
