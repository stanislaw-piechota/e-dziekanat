import Student from './student';
import Teacher from './teacher';

export default interface JwtResponse {
  token: string;
  type: string;
  email: string;
  role: "ROLE_STUDENT" | "ROLE_TEACHER";
}
