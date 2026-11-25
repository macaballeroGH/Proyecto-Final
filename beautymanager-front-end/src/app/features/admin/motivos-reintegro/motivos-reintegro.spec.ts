import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MotivosReintegro } from './motivos-reintegro';

describe('MotivosReintegro', () => {
  let component: MotivosReintegro;
  let fixture: ComponentFixture<MotivosReintegro>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MotivosReintegro]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MotivosReintegro);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
