import Teacher from './teacher';
import Subject from './subject';

export default interface Grade {
  id: number;
  value: number;
  weight: number;
  teacher?: Teacher;
  assignment: string;
  comment?: string;
  subject?: Subject;
}
