import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ConstructorEstadisticas } from './constructor-estadisticas';

describe('ConstructorEstadisticas', () => {
  let component: ConstructorEstadisticas;
  let fixture: ComponentFixture<ConstructorEstadisticas>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ConstructorEstadisticas]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ConstructorEstadisticas);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
