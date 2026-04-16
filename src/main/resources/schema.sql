create table if not exists student (
  id int auto_increment primary key,
  fio varchar(255) not null,
  group_name varchar(100)
);

create table if not exists discipline (
  id int auto_increment primary key,
  name varchar(255) not null,
  description varchar(500)
);

create table if not exists teacher (
  id int auto_increment primary key,
  fio varchar(255) not null,
  department varchar(255)
);

create table if not exists grade (
  id int auto_increment primary key,
  student_id int,
  discipline_id int,
  teacher_id int,
  grade int,
  date date,
  constraint fk_grade_student foreign key (student_id) references student(id),
  constraint fk_grade_discipline foreign key (discipline_id) references discipline(id),
  constraint fk_grade_teacher foreign key (teacher_id) references teacher(id),
  constraint unique_student_discipline_date unique (student_id, discipline_id, date)
);