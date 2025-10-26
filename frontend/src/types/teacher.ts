import Subject from './subject';

export default interface Teacher {
  id: number;
  firstName: string;
  lastName: string;
  contactHours: string;
  title: string;
  email: string;
  subjects?: Subject[]
}
