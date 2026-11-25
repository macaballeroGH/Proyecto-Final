import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TipoGasto } from './tipo-gasto';

describe('TipoGasto', () => {
  let component: TipoGasto;
  let fixture: ComponentFixture<TipoGasto>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TipoGasto]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TipoGasto);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
