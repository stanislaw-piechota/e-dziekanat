import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherRemoveButtonComponent } from './teacher-remove-button.component';

describe('TeacherRemoveButtonComponent', () => {
  let component: TeacherRemoveButtonComponent;
  let fixture: ComponentFixture<TeacherRemoveButtonComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherRemoveButtonComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherRemoveButtonComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
