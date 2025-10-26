import Subject from './subject';
import Grade from './grade';

export default interface Student {
  id: number;
  firstName: string;
  lastName: string;
  semester: number;
  major: string;
  email: string;
  subjects?: Subject[]
  grades?: Grade[]
}
