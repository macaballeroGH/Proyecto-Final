import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CierreLocal } from './cierre-local';

describe('CierreLocal', () => {
  let component: CierreLocal;
  let fixture: ComponentFixture<CierreLocal>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CierreLocal]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CierreLocal);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
